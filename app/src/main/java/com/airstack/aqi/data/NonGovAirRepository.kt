package com.airstack.aqi.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

class NonGovAirRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("airstack_cache_v2", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }
    private val govBlocklist = listOf("cpcb", "dpcc", "hspcb", "safar", "imd", "gov.in")

    fun loadCachedSnapshots(): Map<LocationZone, ZoneSnapshot> {
        val raw = prefs.getString(KEY_SNAPSHOTS, null) ?: return defaultSnapshots()
        return runCatching {
            json.decodeFromString<Map<LocationZone, ZoneSnapshot>>(raw)
        }.getOrElse { defaultSnapshots() }
    }

    fun loadTasks(): List<StudyTaskItem> {
        val completedIds = prefs.getStringSet(KEY_COMPLETED_TASKS, null)
        return StudyChecklistCatalog.defaultTasks().map { task ->
            if (completedIds == null) task else task.copy(completed = completedIds.contains(task.id))
        }
    }

    fun toggleTaskCompleted(taskId: String): List<StudyTaskItem> {
        val current = loadTasks()
        val updated = current.map { if (it.id == taskId) it.copy(completed = !it.completed) else it }
        val doneIds = updated.filter { it.completed }.map { it.id }.toSet()
        prefs.edit().putStringSet(KEY_COMPLETED_TASKS, doneIds).apply()
        return updated
    }

    fun loadEnabledModules(): List<StackModule> {
        val raw = prefs.getString(KEY_MODULES, null) ?: return StackModule.entries.toList()
        val parsed = raw.split(",").mapNotNull { name ->
            StackModule.entries.firstOrNull { it.name == name }
        }
        return if (parsed.isEmpty()) StackModule.entries.toList() else parsed
    }

    fun saveEnabledModules(modules: List<StackModule>) {
        val safe = if (modules.isEmpty()) listOf(StackModule.SURAJKUND_AQI) else modules
        prefs.edit().putString(KEY_MODULES, safe.joinToString(",") { it.name }).apply()
    }

    fun loadSelectedDate(): String = prefs.getString(KEY_SELECTED_DATE, "2026-12-01") ?: "2026-12-01"

    fun saveSelectedDate(date: String) {
        prefs.edit().putString(KEY_SELECTED_DATE, date).apply()
    }

    suspend fun refreshAll(): Result<Map<LocationZone, ZoneSnapshot>> = withContext(Dispatchers.IO) {
        runCatching {
            val base = loadCachedSnapshots().toMutableMap()
            val airGradientNodes = fetchAirGradientWorldNodes()

            LocationZone.entries.forEach { zone ->
                val existing = base[zone] ?: defaultSnapshots().getValue(zone)
                val camsResult = fetchOpenMeteo(zone)
                val nearbyOptical = airGradientNodes
                    .map { node -> node to haversineKm(zone.lat, zone.lon, node.lat, node.lon) }
                    .filter { (_, dist) -> dist <= 22.0 }
                    .sortedBy { it.second }
                    .take(4)
                    .map { (node, dist) ->
                        SourceReading(
                            id = "ag_${node.id}_${zone.name}",
                            name = "AirGradient · ${node.name}",
                            shortName = "AG · ${node.name.take(14)}",
                            type = "Citizen Optical",
                            distanceLabel = String.format("%.1f km", dist),
                            pm1 = node.pm1,
                            pm25 = node.pm25,
                            pm10 = node.pm10,
                            timestamp = "Live",
                            url = "https://www.airgradient.com/map/"
                        )
                    }

                val retainedModels = existing.sources.filter { src ->
                    !src.id.startsWith("ag_") && !src.id.startsWith("cams_")
                }

                val updatedSources = buildList {
                    if (nearbyOptical.isNotEmpty()) addAll(nearbyOptical)
                    else addAll(existing.sources.filter { it.id.startsWith("ag_") })
                    if (camsResult != null) add(camsResult.reading)
                    else existing.sources.firstOrNull { it.id.startsWith("cams_") }?.let { add(it) }
                    addAll(retainedModels)
                }.filterNot { src ->
                    govBlocklist.any { blocked -> src.name.lowercase().contains(blocked) }
                }

                base[zone] = existing.copy(
                    updatedLabel = camsResult?.updatedLabel ?: existing.updatedLabel,
                    tempC = camsResult?.tempC ?: existing.tempC,
                    humidityPct = camsResult?.humidityPct ?: existing.humidityPct,
                    windKmh = camsResult?.windKmh ?: existing.windKmh,
                    sources = updatedSources,
                    hourly = camsResult?.hourly?.takeIf { it.isNotEmpty() } ?: existing.hourly
                )
            }

            prefs.edit().putString(KEY_SNAPSHOTS, json.encodeToString(base.toMap())).apply()
            base.toMap()
        }
    }

    private data class AgNode(
        val id: String, val name: String, val lat: Double, val lon: Double,
        val pm1: Double?, val pm25: Double, val pm10: Double
    )

    private data class CamsFetch(
        val reading: SourceReading, val updatedLabel: String,
        val tempC: Double, val humidityPct: Int, val windKmh: Double,
        val hourly: List<HourlyPoint>
    )

    private fun fetchAirGradientWorldNodes(): List<AgNode> {
        val body = httpGet("https://api.airgradient.com/public/api/v1/world/locations/measures/current")
            ?: return emptyList()
        return runCatching {
            val arr = json.parseToJsonElement(body).jsonArray
            arr.mapNotNull { el ->
                val o = el.jsonObject
                val lat = o["latitude"]?.jsonPrimitive?.doubleOrNull ?: return@mapNotNull null
                val lon = o["longitude"]?.jsonPrimitive?.doubleOrNull ?: return@mapNotNull null
                if (lat !in 28.2..28.9 || lon !in 76.9..77.6) return@mapNotNull null
                val pm25 = o["pm02"]?.jsonPrimitive?.doubleOrNull ?: return@mapNotNull null
                val pm10 = o["pm10"]?.jsonPrimitive?.doubleOrNull ?: pm25
                val pm1 = o["pm01"]?.jsonPrimitive?.doubleOrNull
                val name = o["publicLocationName"]?.jsonPrimitive?.content
                    ?: o["locationName"]?.jsonPrimitive?.content
                    ?: "Citizen Node"
                if (govBlocklist.any { name.lowercase().contains(it) }) return@mapNotNull null
                AgNode(
                    id = o["locationId"]?.jsonPrimitive?.content ?: name.hashCode().toString(),
                    name = name, lat = lat, lon = lon, pm1 = pm1, pm25 = pm25, pm10 = pm10
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun fetchOpenMeteo(zone: LocationZone): CamsFetch? {
        val aqBody = httpGet(
            "https://air-quality-api.open-meteo.com/v1/air-quality" +
                "?latitude=${zone.lat}&longitude=${zone.lon}" +
                "&current=pm10,pm2_5&hourly=pm10,pm2_5&past_hours=1&forecast_hours=6&timezone=Asia%2FKolkata"
        ) ?: return null
        val wxBody = httpGet(
            "https://api.open-meteo.com/v1/forecast" +
                "?latitude=${zone.lat}&longitude=${zone.lon}" +
                "&current=temperature_2m,relative_humidity_2m,wind_speed_10m&timezone=Asia%2FKolkata"
        )

        return runCatching {
            val aq = json.parseToJsonElement(aqBody).jsonObject
            val cur = aq["current"]?.jsonObject ?: return null
            val pm25 = cur["pm2_5"]?.jsonPrimitive?.doubleOrNull ?: return null
            val pm10 = cur["pm10"]?.jsonPrimitive?.doubleOrNull ?: pm25
            val timeStr = cur["time"]?.jsonPrimitive?.content.orEmpty()
            val hhmm = if (timeStr.length >= 16) "${timeStr.substring(11, 16)} IST" else "Live"

            val hourlyObj = aq["hourly"]?.jsonObject
            val times = hourlyObj?.get("time")?.jsonArray.orEmpty()
            val h25 = hourlyObj?.get("pm2_5")?.jsonArray.orEmpty()
            val h10 = hourlyObj?.get("pm10")?.jsonArray.orEmpty()
            val points = times.indices.take(6).mapNotNull { i ->
                val v25 = h25.getOrNull(i)?.jsonPrimitive?.doubleOrNull ?: return@mapNotNull null
                val v10 = h10.getOrNull(i)?.jsonPrimitive?.doubleOrNull ?: v25
                val rawT = times[i].jsonPrimitive.content
                val label = if (i == 0) "Now" else if (rawT.length >= 16) rawT.substring(11, 16) else rawT
                HourlyPoint(label, v25, v10)
            }

            var temp = 17.0; var rh = 80; var wind = 2.5
            if (wxBody != null) {
                val wxCur = json.parseToJsonElement(wxBody).jsonObject["current"]?.jsonObject
                temp = wxCur?.get("temperature_2m")?.jsonPrimitive?.doubleOrNull ?: temp
                rh = wxCur?.get("relative_humidity_2m")?.jsonPrimitive?.intOrNull ?: rh
                wind = wxCur?.get("wind_speed_10m")?.jsonPrimitive?.doubleOrNull ?: wind
            }

            CamsFetch(
                reading = SourceReading(
                    id = "cams_${zone.name.lowercase()}",
                    name = "Open-Meteo · Copernicus CAMS",
                    shortName = "Copernicus CAMS",
                    type = "EU Satellite Model",
                    distanceLabel = "0.0 km Grid",
                    pm1 = null, pm25 = pm25, pm10 = pm10,
                    timestamp = hhmm,
                    url = "https://open-meteo.com/en/docs/air-quality-api"
                ),
                updatedLabel = hhmm, tempC = temp, humidityPct = rh, windKmh = wind, hourly = points
            )
        }.getOrNull()
    }

    private fun httpGet(urlStr: String): String? = runCatching {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8000; readTimeout = 8000; requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
        }
        try {
            if (conn.responseCode in 200..299) conn.inputStream.bufferedReader().use { it.readText() } else null
        } finally { conn.disconnect() }
    }.getOrNull()

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        return 2 * r * asin(sqrt(a))
    }

    companion object {
        private const val KEY_SNAPSHOTS = "snapshots_v2"
        private const val KEY_COMPLETED_TASKS = "completed_tasks_v2"
        private const val KEY_MODULES = "enabled_modules_v2"
        private const val KEY_SELECTED_DATE = "selected_date_v2"
    }
}
