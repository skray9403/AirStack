package com.airstack.aqi.data

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Serializable
enum class LocationZone(
    val displayName: String,
    val shortName: String,
    val lat: Double,
    val lon: Double
) {
    SURAJKUND("Surajkund, Faridabad", "Surajkund", 28.4835, 77.2827),
    DELHI("Delhi", "Delhi", 28.6139, 77.2090)
}

@Serializable
enum class MetricFocus(val label: String, val unit: String) {
    PM25("PM2.5", "µg/m³"),
    PM10("PM10", "µg/m³"),
    PM1("PM1.0", "µg/m³")
}

/**
 * Extensible registry of modular widget cards that can be mixed, matched,
 * toggled, and reordered in both the in-app Apple Smart Stack and the
 * home-screen Glance Mix & Match Stack widget.
 */
@Serializable
enum class StackModule(val title: String, val subtitle: String) {
    SURAJKUND_AQI("Surajkund · Faridabad AQI", "Non-gov PM2.5, PM10 & PM1.0"),
    DELHI_AQI("Delhi AQI", "Non-gov PM2.5, PM10 & PM1.0"),
    DAILY_CHECKLIST("Daily Study Checklist", "Day-by-day tasks + YouTube deep links"),
    PM1_OPTICAL("PM1.0 Optical Nodes", "Live AirGradient citizen laser sensors"),
    HOURLY_CAMS("CAMS 6h Satellite Curve", "Hourly PM2.5 / PM10 dispersion forecast")
}

enum class AppViewMode(val label: String) {
    SMART_STACK("Stack"),
    CHECKLIST("Checklist"),
    DASHBOARD("Weather"),
    MIX_MATCH("Mix & Match"),
    SOURCES("Sources")
}

enum class ThemeMode(val label: String) {
    PIXEL_DARK("Pixel Dark"),
    PIXEL_LIGHT("Pixel Light"),
    AMOLED("AMOLED")
}

@Immutable
@Serializable
data class SourceReading(
    val id: String,
    val name: String,
    val shortName: String,
    val type: String,
    val distanceLabel: String,
    val pm1: Double?,
    val pm25: Double,
    val pm10: Double,
    val timestamp: String,
    val url: String
)

@Immutable
@Serializable
data class HourlyPoint(
    val timeLabel: String,
    val pm25: Double,
    val pm10: Double
)

@Immutable
@Serializable
data class ZoneSnapshot(
    val zone: LocationZone,
    val updatedLabel: String,
    val tempC: Double,
    val humidityPct: Int,
    val windKmh: Double,
    val sources: List<SourceReading>,
    val hourly: List<HourlyPoint>
) {
    val consensusPm25: Double
        get() = sources.map { it.pm25 }.average().takeIf { !it.isNaN() } ?: 0.0

    val consensusPm10: Double
        get() = sources.map { it.pm10 }.average().takeIf { !it.isNaN() } ?: 0.0

    val consensusPm1: Double?
        get() {
            val vals = sources.mapNotNull { it.pm1 }
            return if (vals.isEmpty()) null else vals.average()
        }

    val opticalNodeCount: Int
        get() = sources.count { it.pm1 != null }

    fun valueFor(metric: MetricFocus): Double? = when (metric) {
        MetricFocus.PM25 -> consensusPm25
        MetricFocus.PM10 -> consensusPm10
        MetricFocus.PM1 -> consensusPm1
    }
}

@Immutable
data class AirQualityUiState(
    val snapshots: Map<LocationZone, ZoneSnapshot> = defaultSnapshots(),
    val tasks: List<StudyTaskItem> = StudyChecklistCatalog.defaultTasks(),
    val selectedDate: String = "2026-12-01",
    val enabledModules: List<StackModule> = StackModule.entries.toList(),
    val activeZone: LocationZone = LocationZone.SURAJKUND,
    val activeMetric: MetricFocus = MetricFocus.PM25,
    val viewMode: AppViewMode = AppViewMode.SMART_STACK,
    val themeMode: ThemeMode = ThemeMode.PIXEL_DARK,
    val isRefreshing: Boolean = false,
    val statusMessage: String? = null
) {
    val currentSnapshot: ZoneSnapshot
        get() = snapshots[activeZone] ?: defaultSnapshots().getValue(LocationZone.SURAJKUND)

    val availableDates: List<String>
        get() = tasks.map { it.date }.distinct().sorted()

    fun tasksForDate(date: String): List<StudyTaskItem> =
        tasks.filter { it.date == date || it.id == "meds_daily" }
            .sortedBy { if (it.id == "meds_daily") "00:00" else it.timeLabel }
}

fun defaultSnapshots(): Map<LocationZone, ZoneSnapshot> = mapOf(
    LocationZone.SURAJKUND to ZoneSnapshot(
        zone = LocationZone.SURAJKUND,
        updatedLabel = "09:25 IST",
        tempC = 17.3,
        humidityPct = 80,
        windKmh = 2.8,
        sources = listOf(
            SourceReading("ag_gk1", "AirGradient · GK1 (Oberoi)", "AG · GK1", "Citizen Optical", "8.3 km NW", 127.2, 265.6, 286.5, "09:25 IST", "https://www.airgradient.com/map/"),
            SourceReading("ag_noida26", "AirGradient · Sector 26 Noida", "AG · Noida S26", "Citizen Optical", "11.8 km NE", 112.5, 246.8, 264.2, "09:26 IST", "https://www.airgradient.com/map/"),
            SourceReading("ag_noida51", "AirGradient · Sector 51 Noida", "AG · Noida S51", "Citizen Optical", "12.8 km NE", 109.3, 225.3, 239.8, "09:25 IST", "https://www.airgradient.com/map/"),
            SourceReading("cams_skd", "Open-Meteo · Copernicus CAMS", "Copernicus CAMS", "EU Satellite Model", "0.0 km Grid", null, 230.0, 231.4, "08:30 IST", "https://open-meteo.com/en/docs/air-quality-api"),
            SourceReading("accu_fbd", "AccuWeather · Plume Model", "AccuWeather", "Commercial Model", "Faridabad", null, 230.0, 201.0, "1 Dec", "https://www.accuweather.com/en/in/faridabad/202446/air-quality-index/202446"),
            SourceReading("plume_fbd", "Plume Labs · Air Report", "Plume Labs", "AI Model", "Faridabad", null, 118.0, 234.0, "03:30 IST", "https://air.plumelabs.com/air-quality-in-Faridabad-5kTl")
        ),
        hourly = listOf(
            HourlyPoint("Now", 230.0, 231.4),
            HourlyPoint("09:00", 210.5, 211.4),
            HourlyPoint("10:00", 182.1, 183.5),
            HourlyPoint("11:00", 145.8, 148.1),
            HourlyPoint("12:00", 113.9, 116.4),
            HourlyPoint("13:00", 93.8, 96.2)
        )
    ),
    LocationZone.DELHI to ZoneSnapshot(
        zone = LocationZone.DELHI,
        updatedLabel = "09:25 IST",
        tempC = 17.0,
        humidityPct = 83,
        windKmh = 2.3,
        sources = listOf(
            SourceReading("ag_gk1_d", "AirGradient · GK1 (South Delhi)", "AG · GK1", "Citizen Optical", "7.8 km SE", 127.2, 265.6, 286.5, "09:25 IST", "https://www.airgradient.com/map/"),
            SourceReading("ag_vk_d", "AirGradient · Vasant Kunj", "AG · Vasant Kunj", "Citizen Optical", "11.3 km SW", 100.0, 188.7, 198.8, "09:25 IST", "https://www.airgradient.com/map/"),
            SourceReading("cams_del", "Open-Meteo · Copernicus CAMS", "Copernicus CAMS", "EU Satellite Model", "0.0 km Central", null, 209.5, 210.5, "08:30 IST", "https://open-meteo.com/en/docs/air-quality-api"),
            SourceReading("accu_del", "AccuWeather · Plume Model", "AccuWeather", "Commercial Model", "New Delhi", null, 228.0, 177.0, "1 Dec", "https://www.accuweather.com/en/in/new-delhi/187745/air-quality-index/187745"),
            SourceReading("plume_del", "Plume Labs · Air Report", "Plume Labs", "AI Model", "Delhi", null, 84.0, 137.0, "Latest", "https://air.plumelabs.com/air-quality-in-Delhi-5lf0")
        ),
        hourly = listOf(
            HourlyPoint("Now", 209.5, 210.5),
            HourlyPoint("09:00", 190.9, 191.9),
            HourlyPoint("10:00", 170.0, 170.9),
            HourlyPoint("11:00", 140.6, 142.0),
            HourlyPoint("12:00", 110.4, 112.2),
            HourlyPoint("13:00", 92.0, 94.1)
        )
    )
)
