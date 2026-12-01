package com.airstack.aqi.ui

import android.appwidget.AppWidgetManager
import android.content.ComponentName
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
import com.airstack.aqi.ui.components.ExpressiveDashboardView
import com.airstack.aqi.ui.components.ExpressiveShapesView
import com.airstack.aqi.ui.theme.AirStackTheme
import com.airstack.aqi.ui.theme.LocalAirTokens
import com.airstack.aqi.widget.AirQualityWidgetReceiver
import kotlin.math.roundToInt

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
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("AirStack", color = tokens.primaryInk, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Surajkund & Delhi · Non-Gov Only", color = tokens.secondaryInk, fontSize = 12.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillButton(state.themeMode.label, tokens.tileSurface, tokens.primaryInk) {
                            viewModel.cycleTheme()
                        }
                        PillButton(
                            if (state.isRefreshing) "Syncing…" else "Sync",
                            tokens.accentBlue,
                            tokens.accentBlueInk
                        ) { viewModel.refreshLive() }
                    }
                }

                // Zone + Metric Switcher Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        LocationZone.entries.forEach { z ->
                            val sel = z == state.activeZone
                            PillButton(
                                text = z.shortName,
                                bg = if (sel) tokens.accentBlue else tokens.tileSurface,
                                fg = if (sel) tokens.accentBlueInk else tokens.secondaryInk
                            ) { viewModel.selectZone(z) }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        MetricFocus.entries.forEach { m ->
                            val sel = m == state.activeMetric
                            PillButton(
                                text = m.label,
                                bg = if (sel) tokens.tileActive else tokens.tileSurface,
                                fg = if (sel) tokens.primaryInk else tokens.secondaryInk
                            ) { viewModel.selectMetric(m) }
                        }
                    }
                }

                state.statusMessage?.let { msg ->
                    Text(msg, color = tokens.accentBlue, fontSize = 12.sp)
                }

                // Active View Mode
                val surajkund = state.snapshots.getValue(LocationZone.SURAJKUND)
                val delhi = state.snapshots.getValue(LocationZone.DELHI)

                when (state.viewMode) {
                    AppViewMode.SMART_STACK -> {
                        Text("SWIPE VERTICALLY · APPLE-STYLE SMART STACK", color = tokens.mutedInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        AppleSmartStack(
                            surajkund = surajkund,
                            delhi = delhi,
                            activeMetric = state.activeMetric,
                            onSelectZone = { viewModel.selectZone(it) }
                        )
                        ExpressiveShapesView(state.currentSnapshot) { viewModel.selectMetric(it) }
                    }
                    AppViewMode.DASHBOARD -> {
                        ExpressiveDashboardView(state.currentSnapshot, state.activeMetric) { viewModel.selectMetric(it) }
                    }
                    AppViewMode.WATCHLIST -> {
                        AppleSmartStack(
                            surajkund = surajkund,
                            delhi = delhi,
                            activeMetric = state.activeMetric,
                            onSelectZone = { viewModel.selectZone(it) }
                        )
                    }
                    AppViewMode.SHAPES -> {
                        ExpressiveShapesView(state.currentSnapshot) { viewModel.selectMetric(it) }
                    }
                    AppViewMode.SOURCES -> {
                        Surface(shape = RoundedCornerShape(26.dp), color = tokens.widgetSurface, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Non-Gov Sources (${state.currentSnapshot.zone.displayName})", color = tokens.primaryInk, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                state.currentSnapshot.sources.forEach { s ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(tokens.tileSurface)
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(s.name, color = tokens.primaryInk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                            Text("${s.type} · ${s.distanceLabel}", color = tokens.secondaryInk, fontSize = 11.sp)
                                        }
                                        Text(
                                            "2.5:${s.pm25.roundToInt()}  10:${s.pm10.roundToInt()}  1:${s.pm1?.roundToInt() ?: "—"}",
                                            color = tokens.accentBlue,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Pin Home Screen Glance Widget Button
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = tokens.tileSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val mgr = AppWidgetManager.getInstance(context)
                            val provider = ComponentName(context, AirQualityWidgetReceiver::class.java)
                            if (mgr.isRequestPinAppWidgetSupported) {
                                mgr.requestPinAppWidget(provider, null, null)
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Pin Adaptive Widget to Home Screen", color = tokens.primaryInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Morphs 2×2 · 4×1 · 4×2 · 4×3 + tap-to-flip stack cards", color = tokens.secondaryInk, fontSize = 11.sp)
                        }
                        Text("Pin", color = tokens.accentBlue, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }

                Spacer(Modifier.height(72.dp))
            }

            // Bottom Floating Pixel Pill Bar (Multi-View Switcher)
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
                    PillButton(
                        text = mode.label,
                        bg = if (sel) tokens.tileActive else tokens.sheet,
                        fg = if (sel) tokens.primaryInk else tokens.secondaryInk
                    ) { viewModel.selectViewMode(mode) }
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
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = fg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
