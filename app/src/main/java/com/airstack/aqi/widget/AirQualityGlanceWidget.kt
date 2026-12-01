package com.airstack.aqi.widget

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.airstack.aqi.R
import com.airstack.aqi.data.LocationZone
import com.airstack.aqi.data.NonGovAirRepository
import com.airstack.aqi.data.StackModule
import com.airstack.aqi.data.StudyTaskItem
import com.airstack.aqi.data.TaskActionKind
import com.airstack.aqi.data.ZoneSnapshot
import kotlin.math.roundToInt

/**
 * Widget 1: Extensible Mix & Match Home-Screen Stack.
 * Uses Glance LazyColumn for vertical scrolling + Prev/Next card cycling across
 * whatever modules the user enabled in the app's Mix & Match Studio.
 */
class AirQualityGlanceWidget : GlanceAppWidget() {

    override val stateDefinition = PreferencesGlanceStateDefinition
    override val sizeMode = SizeMode.Responsive(
        setOf(SMALL_PEBBLE, WIDE_GLANCE, MEDIUM_WATCHLIST, LARGE_DASHBOARD)
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repo = NonGovAirRepository(context)
        val snapshots = repo.loadCachedSnapshots()
        val modules = repo.loadEnabledModules()
        val selectedDate = repo.loadSelectedDate()
        val tasks = repo.loadTasks().filter { it.date == selectedDate || it.id == "meds_daily" }

        provideContent {
            GlanceTheme {
                val prefs = currentState<Preferences>()
                val page = (prefs[KEY_STACK_PAGE] ?: 0).mod(modules.size.coerceAtLeast(1))
                val size = LocalSize.current
                val surajkund = snapshots.getValue(LocationZone.SURAJKUND)
                val delhi = snapshots.getValue(LocationZone.DELHI)

                when {
                    size.width < 220.dp ->
                        PebbleCardGlance(if (page % 2 == 0) surajkund else delhi, page % 2 == 1)
                    size.height < 110.dp ->
                        AtAGlancePill(if (page % 2 == 0) surajkund else delhi)
                    else ->
                        ScrollableMixMatchStack(
                            modules = modules,
                            activeIndex = page,
                            surajkund = surajkund,
                            delhi = delhi,
                            selectedDate = selectedDate,
                            tasks = tasks
                        )
                }
            }
        }
    }

    @Composable
    private fun ScrollableMixMatchStack(
        modules: List<StackModule>,
        activeIndex: Int,
        surajkund: ZoneSnapshot,
        delhi: ZoneSnapshot,
        selectedDate: String,
        tasks: List<StudyTaskItem>
    ) {
        val activeMod = modules[activeIndex]
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .cornerRadius(28.dp)
                .background(GlanceTheme.colors.surface)
                .padding(14.dp)
        ) {
            // Top Stack Control Header (Prev / Module Title / Next / Sync)
            Row(
                modifier = GlanceModifier.fillMaxWidth().padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "◀",
                    style = TextStyle(color = GlanceTheme.colors.primary, fontSize = 14.sp, fontWeight = FontWeight.Bold),
                    modifier = GlanceModifier
                        .cornerRadius(12.dp)
                        .background(GlanceTheme.colors.secondaryContainer)
                        .clickable(actionRunCallback<PrevStackCardAction>())
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
                Spacer(GlanceModifier.width(8.dp))
                Text(
                    text = "${activeMod.title} (${activeIndex + 1}/${modules.size})",
                    style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 12.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    modifier = GlanceModifier.defaultWeight()
                )
                Text(
                    text = "▶",
                    style = TextStyle(color = GlanceTheme.colors.primary, fontSize = 14.sp, fontWeight = FontWeight.Bold),
                    modifier = GlanceModifier
                        .cornerRadius(12.dp)
                        .background(GlanceTheme.colors.secondaryContainer)
                        .clickable(actionRunCallback<NextStackCardAction>())
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
                Spacer(GlanceModifier.width(6.dp))
                Text(
                    text = "↻",
                    style = TextStyle(color = GlanceTheme.colors.primary, fontSize = 15.sp, fontWeight = FontWeight.Bold),
                    modifier = GlanceModifier.clickable(actionRunCallback<RefreshWidgetAction>()).padding(4.dp)
                )
            }

            // Full-bleed scrollable content for active card
            when (activeMod) {
                StackModule.SURAJKUND_AQI -> WeatherParityAqiBody(surajkund)
                StackModule.DELHI_AQI -> WeatherParityAqiBody(delhi)
                StackModule.DAILY_CHECKLIST -> ChecklistGlanceBody(selectedDate, tasks)
                StackModule.PM1_OPTICAL -> OpticalNodesGlanceBody(surajkund)
                StackModule.HOURLY_CAMS -> HourlyForecastGlanceBody(surajkund)
            }
        }
    }

    companion object {
        val KEY_STACK_PAGE = intPreferencesKey("stack_page")
        private val SMALL_PEBBLE = DpSize(110.dp, 110.dp)
        private val WIDE_GLANCE = DpSize(250.dp, 60.dp)
        private val MEDIUM_WATCHLIST = DpSize(250.dp, 130.dp)
        private val LARGE_DASHBOARD = DpSize(250.dp, 220.dp)
    }
}

/**
 * Widget 2: Dedicated Google-Weather-Parity Oval / Pebble Adaptive Widget.
 * Starts as an organic oval/pebble at 2x2 and morphs cleanly as you resize it.
 */
class AirPebbleGlanceWidget : GlanceAppWidget() {
    override val stateDefinition = PreferencesGlanceStateDefinition
    override val sizeMode = SizeMode.Responsive(
        setOf(DpSize(110.dp, 110.dp), DpSize(250.dp, 60.dp), DpSize(250.dp, 140.dp), DpSize(250.dp, 230.dp))
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshots = NonGovAirRepository(context).loadCachedSnapshots()
        provideContent {
            GlanceTheme {
                val prefs = currentState<Preferences>()
                val page = (prefs[AirQualityGlanceWidget.KEY_STACK_PAGE] ?: 0) % 4
                val size = LocalSize.current
                val zone = if (page % 2 == 0) LocationZone.SURAJKUND else LocationZone.DELHI
                val snap = snapshots.getValue(zone)

                when {
                    size.width < 220.dp -> PebbleCardGlance(snap, showPm1Scallop = page >= 2)
                    size.height < 110.dp -> AtAGlancePill(snap)
                    else -> Column(
                        modifier = GlanceModifier
                            .fillMaxSize()
                            .cornerRadius(28.dp)
                            .background(GlanceTheme.colors.surface)
                            .clickable(actionRunCallback<NextStackCardAction>())
                            .padding(14.dp)
                    ) {
                        WeatherParityAqiBody(snap)
                    }
                }
            }
        }
    }
}

/**
 * Widget 3: Dedicated Daily Study Checklist Home-Screen Widget.
 * Supports Prev/Next day navigation, persistent checkboxes, and 1-tap YouTube/Task launch.
 */
class DailyChecklistGlanceWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repo = NonGovAirRepository(context)
        val allTasks = repo.loadTasks()
        val selectedDate = repo.loadSelectedDate()
        val dayTasks = allTasks.filter { it.date == selectedDate || it.id == "meds_daily" }

        provideContent {
            GlanceTheme {
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .cornerRadius(28.dp)
                        .background(GlanceTheme.colors.surface)
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth().padding(bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "◀",
                            style = TextStyle(color = GlanceTheme.colors.primary, fontSize = 14.sp, fontWeight = FontWeight.Bold),
                            modifier = GlanceModifier
                                .cornerRadius(12.dp)
                                .background(GlanceTheme.colors.secondaryContainer)
                                .clickable(actionRunCallback<PrevDayAction>())
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                        Spacer(GlanceModifier.width(8.dp))
                        Text(
                            text = "Checklist · $selectedDate",
                            style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold),
                            modifier = GlanceModifier.defaultWeight()
                        )
                        Text(
                            text = "▶",
                            style = TextStyle(color = GlanceTheme.colors.primary, fontSize = 14.sp, fontWeight = FontWeight.Bold),
                            modifier = GlanceModifier
                                .cornerRadius(12.dp)
                                .background(GlanceTheme.colors.secondaryContainer)
                                .clickable(actionRunCallback<NextDayAction>())
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    ChecklistGlanceBody(selectedDate, dayTasks)
                }
            }
        }
    }
}

@Composable
internal fun PebbleCardGlance(snapshot: ZoneSnapshot, showPm1Scallop: Boolean) {
    val bgRes = if (showPm1Scallop) R.drawable.bg_pixel_scallop_dark else R.drawable.bg_pixel_pebble_dark
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ImageProvider(bgRes))
            .clickable(actionRunCallback<NextStackCardAction>())
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (showPm1Scallop) "PM 1.0 Optical" else "PM 2.5",
                style = TextStyle(color = GlanceTheme.colors.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            )
            val v = if (showPm1Scallop) (snapshot.consensusPm1 ?: 0.0) else snapshot.consensusPm25
            Text(
                text = v.roundToInt().toString(),
                style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 38.sp, fontWeight = FontWeight.Bold)
            )
            Text(
                text = "${snapshot.zone.shortName} · ${snapshot.tempC.roundToInt()}°",
                style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 11.sp)
            )
        }
    }
}

@Composable
internal fun AtAGlancePill(snapshot: ZoneSnapshot) {
    Row(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(32.dp)
            .background(GlanceTheme.colors.surfaceVariant)
            .clickable(actionRunCallback<NextStackCardAction>())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = GlanceModifier.defaultWeight()) {
            Text(
                text = "${snapshot.zone.displayName} · Non-Gov",
                style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            )
            Text(
                text = "PM2.5 ${snapshot.consensusPm25.roundToInt()} · PM10 ${snapshot.consensusPm10.roundToInt()} · PM1 ${snapshot.consensusPm1?.roundToInt() ?: "—"}",
                style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 11.sp)
            )
        }
        Box(
            modifier = GlanceModifier
                .cornerRadius(16.dp)
                .background(GlanceTheme.colors.secondaryContainer)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                text = "${snapshot.tempC.roundToInt()}°C",
                style = TextStyle(color = GlanceTheme.colors.onSecondaryContainer, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
internal fun WeatherParityAqiBody(snapshot: ZoneSnapshot) {
    Column(modifier = GlanceModifier.fillMaxSize()) {
        // Hero row matching Google Weather 4x3
        Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${snapshot.consensusPm25.roundToInt()}",
                style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 38.sp, fontWeight = FontWeight.Bold)
            )
            Spacer(GlanceModifier.width(8.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text("PM2.5 µg/m³", style = TextStyle(color = GlanceTheme.colors.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold))
                Text(
                    "PM10 ${snapshot.consensusPm10.roundToInt()} · PM1 ${snapshot.consensusPm1?.roundToInt() ?: "—"}",
                    style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 11.sp)
                )
            }
            Text(
                text = "${snapshot.tempC.roundToInt()}°C",
                style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            )
        }

        Spacer(GlanceModifier.height(8.dp))

        // Hourly Tonal Boxes (Google Weather 6-box parity)
        Row(modifier = GlanceModifier.fillMaxWidth()) {
            snapshot.hourly.take(5).forEachIndexed { idx, pt ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = GlanceModifier
                        .defaultWeight()
                        .padding(horizontal = 2.dp)
                        .cornerRadius(14.dp)
                        .background(if (idx == 0) GlanceTheme.colors.secondaryContainer else GlanceTheme.colors.surfaceVariant)
                        .padding(vertical = 6.dp)
                ) {
                    Text(pt.timeLabel, style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 9.sp))
                    Text(pt.pm25.roundToInt().toString(), style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 12.sp, fontWeight = FontWeight.Bold))
                }
            }
        }

        Spacer(GlanceModifier.height(8.dp))

        // Scrollable source list filling remaining space cleanly
        LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
            items(snapshot.sources) { src ->
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .cornerRadius(10.dp)
                        .background(GlanceTheme.colors.surfaceVariant)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${src.shortName} · ${src.distanceLabel}",
                        style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 11.sp),
                        modifier = GlanceModifier.defaultWeight(),
                        maxLines = 1
                    )
                    Text(
                        text = "${src.pm25.roundToInt()} µg/m³",
                        style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
internal fun OpticalNodesGlanceBody(snapshot: ZoneSnapshot) {
    val nodes = snapshot.sources.filter { it.pm1 != null }
    LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
        items(nodes) { src ->
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .cornerRadius(14.dp)
                    .background(GlanceTheme.colors.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(src.shortName, style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 12.sp, fontWeight = FontWeight.Bold))
                    Text("${src.distanceLabel} · PM2.5 ${src.pm25.roundToInt()}", style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 10.sp))
                }
                Text("PM1 ${src.pm1?.roundToInt() ?: "—"}", style = TextStyle(color = GlanceTheme.colors.primary, fontSize = 14.sp, fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
internal fun HourlyForecastGlanceBody(snapshot: ZoneSnapshot) {
    LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
        items(snapshot.hourly) { pt ->
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .cornerRadius(12.dp)
                    .background(GlanceTheme.colors.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(pt.timeLabel, style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 12.sp, fontWeight = FontWeight.Bold), modifier = GlanceModifier.defaultWeight())
                Text("PM2.5 ${pt.pm25.roundToInt()} · PM10 ${pt.pm10.roundToInt()}", style = TextStyle(color = GlanceTheme.colors.primary, fontSize = 12.sp, fontWeight = FontWeight.Medium))
            }
        }
    }
}

@Composable
internal fun ChecklistGlanceBody(date: String, tasks: List<StudyTaskItem>) {
    LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
        items(tasks) { task ->
            val openIntent = Intent(Intent.ACTION_VIEW, Uri.parse(task.actionUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .cornerRadius(14.dp)
                    .background(GlanceTheme.colors.surfaceVariant)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Checkbox tap toggles completion state
                Text(
                    text = if (task.completed) "☑" else "☐",
                    style = TextStyle(color = GlanceTheme.colors.primary, fontSize = 16.sp, fontWeight = FontWeight.Bold),
                    modifier = GlanceModifier
                        .clickable(actionRunCallback<ToggleTaskAction>(actionParametersOf(PARAM_TASK_ID to task.id)))
                        .padding(end = 8.dp)
                )
                // Tapping task text opens the exact YouTube video or Google Task
                Column(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .clickable(actionStartActivity(openIntent))
                ) {
                    Text(
                        text = task.title,
                        style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                    Text(
                        text = "${task.timeLabel} · ${task.paper}",
                        style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 9.sp),
                        maxLines = 1
                    )
                }
                if (task.actionKind == TaskActionKind.YOUTUBE) {
                    Text(
                        text = "▶ YT",
                        style = TextStyle(color = GlanceTheme.colors.primary, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        modifier = GlanceModifier
                            .cornerRadius(10.dp)
                            .background(GlanceTheme.colors.secondaryContainer)
                            .clickable(actionStartActivity(openIntent))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

private val PARAM_TASK_ID = ActionParameters.Key<String>("task_id")

class NextStackCardAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val count = NonGovAirRepository(context).loadEnabledModules().size.coerceAtLeast(1)
        updateAppWidgetState(context, glanceId) { prefs ->
            val current = prefs[AirQualityGlanceWidget.KEY_STACK_PAGE] ?: 0
            prefs[AirQualityGlanceWidget.KEY_STACK_PAGE] = (current + 1) % count
        }
        AirQualityGlanceWidget().updateAll(context)
        AirPebbleGlanceWidget().updateAll(context)
    }
}

class PrevStackCardAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val count = NonGovAirRepository(context).loadEnabledModules().size.coerceAtLeast(1)
        updateAppWidgetState(context, glanceId) { prefs ->
            val current = prefs[AirQualityGlanceWidget.KEY_STACK_PAGE] ?: 0
            prefs[AirQualityGlanceWidget.KEY_STACK_PAGE] = (current - 1 + count) % count
        }
        AirQualityGlanceWidget().update(context, glanceId)
    }
}

class ToggleTaskAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val id = parameters[PARAM_TASK_ID] ?: return
        NonGovAirRepository(context).toggleTaskCompleted(id)
        AirQualityGlanceWidget().updateAll(context)
        DailyChecklistGlanceWidget().updateAll(context)
    }
}

class NextDayAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        shiftSelectedDay(context, +1)
        DailyChecklistGlanceWidget().updateAll(context)
        AirQualityGlanceWidget().updateAll(context)
    }
}

class PrevDayAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        shiftSelectedDay(context, -1)
        DailyChecklistGlanceWidget().updateAll(context)
        AirQualityGlanceWidget().updateAll(context)
    }
}

private fun shiftSelectedDay(context: Context, delta: Int) {
    val repo = NonGovAirRepository(context)
    val dates = repo.loadTasks().map { it.date }.distinct().sorted()
    if (dates.isEmpty()) return
    val cur = repo.loadSelectedDate()
    val idx = dates.indexOf(cur).takeIf { it >= 0 } ?: 0
    val nextIdx = (idx + delta + dates.size) % dates.size
    repo.saveSelectedDate(dates[nextIdx])
}

class RefreshWidgetAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        NonGovAirRepository(context).refreshAll()
        AirQualityGlanceWidget().updateAll(context)
        AirPebbleGlanceWidget().updateAll(context)
    }
}

class AirQualityWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = AirQualityGlanceWidget()
}

class AirPebbleWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = AirPebbleGlanceWidget()
}

class DailyChecklistWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DailyChecklistGlanceWidget()
}
