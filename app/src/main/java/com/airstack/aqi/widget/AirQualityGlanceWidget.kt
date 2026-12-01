package com.airstack.aqi.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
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
import com.airstack.aqi.data.LocationZone
import com.airstack.aqi.data.NonGovAirRepository
import com.airstack.aqi.data.ZoneSnapshot
import kotlin.math.roundToInt

/**
 * Adaptive 1st-party Jetpack Glance widget:
 * - Morphs automatically across 2x2, 4x1, 4x2, and 4x3 launcher bounds.
 * - Supports in-widget Apple-style stack cycling (Surajkund -> Delhi -> PM1.0 Optical -> Hourly).
 */
class AirQualityGlanceWidget : GlanceAppWidget() {

    override val stateDefinition = PreferencesGlanceStateDefinition

    override val sizeMode = SizeMode.Responsive(
        setOf(SMALL_PEBBLE, WIDE_GLANCE, MEDIUM_WATCHLIST, LARGE_DASHBOARD)
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repo = NonGovAirRepository(context)
        val snapshots = repo.loadCachedSnapshots()
        provideContent {
            GlanceTheme {
                val prefs = currentState<Preferences>()
                val stackPage = (prefs[KEY_STACK_PAGE] ?: 0) % 4
                val size = LocalSize.current
                val surajkund = snapshots.getValue(LocationZone.SURAJKUND)
                val delhi = snapshots.getValue(LocationZone.DELHI)

                when {
                    size.width >= 250.dp && size.height >= 200.dp ->
                        LargeDashboardGlance(surajkund, delhi, stackPage)
                    size.width >= 250.dp && size.height < 110.dp ->
                        WideAtAGlanceBar(if (stackPage % 2 == 0) surajkund else delhi)
                    size.width >= 250.dp ->
                        MediumStackWatchlistGlance(surajkund, delhi, stackPage)
                    else ->
                        SmallPebbleGlance(if (stackPage % 2 == 0) surajkund else delhi, stackPage)
                }
            }
        }
    }

    @Composable
    private fun SmallPebbleGlance(snapshot: ZoneSnapshot, page: Int) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .cornerRadius(36.dp)
                .background(GlanceTheme.colors.surfaceVariant)
                .clickable(actionRunCallback<NextStackCardAction>())
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (page < 2) "PM 2.5" else "PM 1.0",
                style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            )
            val valNum = if (page < 2) snapshot.consensusPm25 else (snapshot.consensusPm1 ?: 0.0)
            Text(
                text = valNum.roundToInt().toString(),
                style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 36.sp, fontWeight = FontWeight.Bold)
            )
            Text(
                text = "${snapshot.zone.shortName} · Tap ↻",
                style = TextStyle(color = GlanceTheme.colors.primary, fontSize = 11.sp)
            )
        }
    }

    @Composable
    private fun WideAtAGlanceBar(snapshot: ZoneSnapshot) {
        Row(
            modifier = GlanceModifier
                .fillMaxSize()
                .cornerRadius(28.dp)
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
            Text(
                text = "${snapshot.tempC.roundToInt()}°C",
                style = TextStyle(color = GlanceTheme.colors.primary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            )
        }
    }

    @Composable
    private fun MediumStackWatchlistGlance(surajkund: ZoneSnapshot, delhi: ZoneSnapshot, page: Int) {
        val active = if (page == 1) delhi else surajkund
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .cornerRadius(28.dp)
                .background(GlanceTheme.colors.surface)
                .clickable(actionRunCallback<NextStackCardAction>())
                .padding(16.dp)
        ) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${active.zone.displayName} · Stack ${page + 1}/4",
                    style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Medium),
                    modifier = GlanceModifier.defaultWeight()
                )
                Text(
                    text = "Sync ↻",
                    style = TextStyle(color = GlanceTheme.colors.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    modifier = GlanceModifier.clickable(actionRunCallback<RefreshWidgetAction>())
                )
            }
            Spacer(GlanceModifier.height(6.dp))
            Text(
                text = "${active.consensusPm25.roundToInt()} µg/m³",
                style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            )
            Spacer(GlanceModifier.height(8.dp))
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                Text("PM10: ${active.consensusPm10.roundToInt()}", style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 12.sp))
                Spacer(GlanceModifier.width(14.dp))
                Text("PM1.0: ${active.consensusPm1?.roundToInt() ?: "—"} (Optical)", style = TextStyle(color = GlanceTheme.colors.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold))
            }
        }
    }

    @Composable
    private fun LargeDashboardGlance(surajkund: ZoneSnapshot, delhi: ZoneSnapshot, page: Int) {
        val active = if (page % 2 == 1) delhi else surajkund
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .cornerRadius(28.dp)
                .background(GlanceTheme.colors.surface)
                .clickable(actionRunCallback<NextStackCardAction>())
                .padding(16.dp)
        ) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${active.zone.displayName} · Non-Gov",
                    style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Bold),
                    modifier = GlanceModifier.defaultWeight()
                )
                Text(
                    text = "↻",
                    style = TextStyle(color = GlanceTheme.colors.primary, fontSize = 16.sp, fontWeight = FontWeight.Bold),
                    modifier = GlanceModifier.clickable(actionRunCallback<RefreshWidgetAction>())
                )
            }
            Spacer(GlanceModifier.height(4.dp))
            Text(
                text = "PM2.5 ${active.consensusPm25.roundToInt()}  ·  PM10 ${active.consensusPm10.roundToInt()}  ·  PM1 ${active.consensusPm1?.roundToInt() ?: "—"}",
                style = TextStyle(color = GlanceTheme.colors.primary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            )
            Spacer(GlanceModifier.height(10.dp))
            active.sources.take(4).forEach { src ->
                Row(modifier = GlanceModifier.fillMaxWidth().padding(vertical = 3.dp)) {
                    Text(
                        text = "${src.shortName} (${src.distanceLabel})",
                        style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 11.sp),
                        modifier = GlanceModifier.defaultWeight()
                    )
                    Text(
                        text = "${src.pm25.roundToInt()} µg/m³",
                        style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }

    companion object {
        val KEY_STACK_PAGE = intPreferencesKey("stack_page")
        private val SMALL_PEBBLE = DpSize(110.dp, 110.dp)
        private val WIDE_GLANCE = DpSize(250.dp, 60.dp)
        private val MEDIUM_WATCHLIST = DpSize(250.dp, 120.dp)
        private val LARGE_DASHBOARD = DpSize(250.dp, 220.dp)
    }
}

class NextStackCardAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        updateAppWidgetState(context, glanceId) { prefs ->
            val current = prefs[AirQualityGlanceWidget.KEY_STACK_PAGE] ?: 0
            prefs[AirQualityGlanceWidget.KEY_STACK_PAGE] = (current + 1) % 4
        }
        AirQualityGlanceWidget().update(context, glanceId)
    }
}

class RefreshWidgetAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        NonGovAirRepository(context).refreshAll()
        AirQualityGlanceWidget().update(context, glanceId)
    }
}

class AirQualityWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = AirQualityGlanceWidget()
}
