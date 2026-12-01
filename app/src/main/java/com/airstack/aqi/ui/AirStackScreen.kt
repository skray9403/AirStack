package com.airstack.aqi.ui

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airstack.aqi.data.AppViewMode
import com.airstack.aqi.data.LocationZone
import com.airstack.aqi.data.MetricFocus
import com.airstack.aqi.ui.components.AppleSmartStack
import com.airstack.aqi.ui.components.DailyChecklistView
import com.airstack.aqi.ui.components.ExpressiveDashboardView
import com.airstack.aqi.ui.components.ExpressiveShapesRow
import com.airstack.aqi.ui.components.MixMatchBuilderView
import com.airstack.aqi.ui.theme.AirStackTheme
import com.airstack.aqi.ui.theme.LocalAirTokens
import com.airstack.aqi.widget.AirPebbleWidgetReceiver
import com.airstack.aqi.widget.AirQualityWidgetReceiver
import com.airstack.aqi.widget.DailyChecklistWidgetReceiver
import kotlin.math.roundToInt

private fun pinWidget(context: Context, cls: Class<*>) {
    val mgr = AppWidgetManager.getInstance(context)
    if (mgr.isRequestPinAppWidgetSupported) {
        mgr.requestPinAppWidget(ComponentName(context, cls), null, null)
    }
}

@Composable
fun AirStackApp(viewModel: AirStackViewModel) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    AirStackTheme(themeMode = state.themeMode) {
        val tokens = LocalAirTokens.current

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(tokens.canvas)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("AirStack", color = tokens.primaryInk, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Surajkund, Delhi & Daily Checklist", color = tokens.secondaryInk, fontSize = 12.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillButton(state.themeMode.label, tokens.tileSurface, tokens.primaryInk) { viewModel.cycleTheme() }
                        PillButton(if (state.isRefreshing) "Syncing…" else "Sync", tokens.accentBlue, tokens.accentBlueInk) { viewModel.refreshLive() }
                    }
                }

                // Zone + Metric Controls (shown on AQI views)
                if (state.viewMode != AppViewMode.CHECKLIST && state.viewMode != AppViewMode.MIX_MATCH) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            LocationZone.entries.forEach { z ->
                                val sel = z == state.activeZone
                                PillButton(z.shortName, if (sel) tokens.accentBlue else tokens.tileSurface, if (sel) tokens.accentBlueInk else tokens.secondaryInk) {
                                    viewModel.selectZone(z)
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            MetricFocus.entries.forEach { m ->
                                val sel = m == state.activeMetric
                                PillButton(m.label, if (sel) tokens.tileActive else tokens.tileSurface, if (sel) tokens.primaryInk else tokens.secondaryInk) {
                                    viewModel.selectMetric(m)
                                }
                            }
                        }
                    }
                }

                state.statusMessage?.let { Text(it, color = tokens.accentBlue, fontSize = 12.sp) }

                val surajkund = state.snapshots.getValue(LocationZone.SURAJKUND)
                val delhi = state.snapshots.getValue(LocationZone.DELHI)
                val dayTasks = state.tasksForDate(state.selectedDate)

                when (state.viewMode) {
                    AppViewMode.SMART_STACK -> {
                        Text("SWIPE VERTICALLY · MIX & MATCH SMART STACK", color = tokens.mutedInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        AppleSmartStack(
                            modules = state.enabledModules,
                            surajkund = surajkund,
                            delhi = delhi,
                            dayTasks = dayTasks,
                            selectedDate = state.selectedDate,
                            activeMetric = state.activeMetric,
                            onSelectZone = { viewModel.selectZone(it) },
                            onToggleTask = { viewModel.toggleTask(it) }
                        )
                        ExpressiveShapesRow(state.currentSnapshot) { viewModel.selectMetric(it) }
                    }
                    AppViewMode.CHECKLIST -> {
                        DailyChecklistView(
                            availableDates = state.availableDates,
                            selectedDate = state.selectedDate,
                            dayTasks = dayTasks,
                            onSelectDate = { viewModel.selectDate(it) },
                            onToggleTask = { viewModel.toggleTask(it) }
                        )
                    }
                    AppViewMode.DASHBOARD -> {
                        ExpressiveDashboardView(state.currentSnapshot, state.activeMetric) { viewModel.selectMetric(it) }
                    }
                    AppViewMode.MIX_MATCH -> {
                        MixMatchBuilderView(
                            enabledModules = state.enabledModules,
                            onToggleModule = { viewModel.toggleModule(it) },
                            onMoveUp = { viewModel.moveModuleUp(it) },
                            onPinStack = { pinWidget(context, AirQualityWidgetReceiver::class.java) },
                            onPinPebble = { pinWidget(context, AirPebbleWidgetReceiver::class.java) },
                            onPinChecklist = { pinWidget(context, DailyChecklistWidgetReceiver::class.java) }
                        )
                    }
                    AppViewMode.SOURCES -> {
                        Surface(shape = RoundedCornerShape(26.dp), color = tokens.widgetSurface, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Non-Gov Sources (${state.currentSnapshot.zone.displayName})", color = tokens.primaryInk, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                state.currentSnapshot.sources.forEach { s ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(tokens.tileSurface).padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(s.name, color = tokens.primaryInk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                            Text("${s.type} · ${s.distanceLabel}", color = tokens.secondaryInk, fontSize = 11.sp)
                                        }
                                        Text(
                                            "2.5:${s.pm25.roundToInt()}  10:${s.pm10.roundToInt()}  1:${s.pm1?.roundToInt() ?: "—"}",
                                            color = tokens.accentBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(78.dp))
            }

            // Bottom Floating Pixel Pill Bar
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
                    .clip(CircleShape)
                    .background(tokens.sheet)
                    .horizontalScroll(rememberScrollState())
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AppViewMode.entries.forEach { mode ->
                    val sel = mode == state.viewMode
                    PillButton(mode.label, if (sel) tokens.tileActive else tokens.sheet, if (sel) tokens.primaryInk else tokens.secondaryInk) {
                        viewModel.selectViewMode(mode)
                    }
                }
            }
        }
    }
}

@Composable
private fun PillButton(
    text: String,
    bg: androidx.compose.ui.graphics.Color,
    fg: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier.clip(CircleShape).background(bg).clickable(onClick = onClick).padding(horizontal = 13.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = fg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
