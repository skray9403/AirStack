package com.airstack.aqi.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airstack.aqi.data.MetricFocus
import com.airstack.aqi.data.StackModule
import com.airstack.aqi.data.StudyTaskItem
import com.airstack.aqi.data.TaskActionKind
import com.airstack.aqi.data.ZoneSnapshot
import com.airstack.aqi.ui.theme.LocalAirTokens
import com.airstack.aqi.ui.theme.severityFor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun DailyChecklistView(
    availableDates: List<String>,
    selectedDate: String,
    dayTasks: List<StudyTaskItem>,
    onSelectDate: (String) -> Unit,
    onToggleTask: (String) -> Unit
) {
    val tokens = LocalAirTokens.current
    val context = LocalContext.current
    val done = dayTasks.count { it.completed }
    val total = dayTasks.size.coerceAtLeast(1)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Horizontal Day Selector Strip (Nov 25 – Dec 17)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            availableDates.forEach { d ->
                val sel = d == selectedDate
                val shortLabel = d.substring(5) // MM-DD
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (sel) tokens.accentBlue else tokens.tileSurface)
                        .clickable { onSelectDate(d) }
                        .padding(horizontal = 13.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = shortLabel,
                        color = if (sel) tokens.accentBlueInk else tokens.secondaryInk,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(30.dp),
            color = tokens.widgetSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Daily Checklist · $selectedDate", color = tokens.primaryInk, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Tap any lecture to open YouTube · Tap tasks to open Google Tasks", color = tokens.secondaryInk, fontSize = 11.sp)
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(tokens.mintBg)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("$done / ${dayTasks.size}", color = tokens.mint, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                LinearProgressIndicator(
                    progress = { done.toFloat() / total.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = tokens.mint,
                    trackColor = tokens.tileSurface
                )

                dayTasks.forEach { task ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(tokens.tileSurface)
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(
                            checked = task.completed,
                            onCheckedChange = { onToggleTask(task.id) }
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(task.actionUrl)))
                                    }
                                }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(task.timeLabel, color = tokens.accentBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("· ${task.paper}", color = tokens.mutedInk, fontSize = 11.sp)
                            }
                            Text(
                                text = task.title,
                                color = if (task.completed) tokens.mutedInk else tokens.primaryInk,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None
                            )
                            Text(task.note, color = tokens.secondaryInk, fontSize = 11.sp)
                        }

                        val isYt = task.actionKind == TaskActionKind.YOUTUBE
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isYt) tokens.coralBg else tokens.tileActive)
                                .clickable {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(task.actionUrl)))
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (isYt) "▶ Watch" else "Open",
                                color = if (isYt) tokens.coral else tokens.accentBlue,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MixMatchBuilderView(
    enabledModules: List<StackModule>,
    onToggleModule: (StackModule) -> Unit,
    onMoveUp: (StackModule) -> Unit,
    onPinStack: () -> Unit,
    onPinPebble: () -> Unit,
    onPinChecklist: () -> Unit
) {
    val tokens = LocalAirTokens.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(shape = RoundedCornerShape(28.dp), color = tokens.widgetSurface, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Mix & Match Stack Order", color = tokens.primaryInk, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("Choose which cards appear in your in-app Smart Stack and Home Screen Mix & Match widget.", color = tokens.secondaryInk, fontSize = 12.sp)

                val orderedAll = enabledModules + StackModule.entries.filterNot { it in enabledModules }
                orderedAll.forEach { mod ->
                    val enabled = mod in enabledModules
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(tokens.tileSurface)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mod.title, color = tokens.primaryInk, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(mod.subtitle, color = tokens.secondaryInk, fontSize = 11.sp)
                        }
                        if (enabled && enabledModules.indexOf(mod) > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(tokens.tileActive)
                                    .clickable { onMoveUp(mod) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text("↑", color = tokens.primaryInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(8.dp))
                        }
                        Switch(checked = enabled, onCheckedChange = { onToggleModule(mod) })
                    }
                }
            }
        }

        // Pin any of the 3 Home-Screen Widgets directly
        Surface(shape = RoundedCornerShape(28.dp), color = tokens.widgetSurface, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Pin Home-Screen Widgets", color = tokens.primaryInk, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                PinActionRow("Mix & Match Scrollable Stack", "4×3 / 4×2 · Scroll + cycle all enabled modules", onPinStack)
                PinActionRow("Oval & Pebble AQI (Weather Parity)", "2×2 Pebble → 4×1 Glance → 4×2 Watchlist → 4×3 Dashboard", onPinPebble)
                PinActionRow("Daily Study Checklist Widget", "4×3 · Prev/Next day, checkboxes & YouTube links", onPinChecklist)
            }
        }
    }
}

@Composable
private fun PinActionRow(title: String, subtitle: String, onPin: () -> Unit) {
    val tokens = LocalAirTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(tokens.tileSurface)
            .clickable(onClick = onPin)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = tokens.primaryInk, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = tokens.secondaryInk, fontSize = 11.sp)
        }
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(tokens.accentBlue)
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Text("Pin", color = tokens.accentBlueInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ExpressiveDashboardView(
    snapshot: ZoneSnapshot,
    metric: MetricFocus,
    onSelectMetric: (MetricFocus) -> Unit
) {
    val tokens = LocalAirTokens.current
    val hero = snapshot.valueFor(metric)
    val sev = severityFor(metric, hero, tokens)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(shape = RoundedCornerShape(30.dp), color = tokens.widgetSurface, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(snapshot.zone.displayName, color = tokens.primaryInk, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("${snapshot.tempC}°C · ${snapshot.humidityPct}% RH · ${snapshot.windKmh} km/h", color = tokens.secondaryInk, fontSize = 11.sp)
                    }
                    Box(modifier = Modifier.clip(CircleShape).background(sev.bg).padding(horizontal = 10.dp, vertical = 4.dp)) {
                        Text(sev.label, color = sev.fg, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(hero?.roundToInt()?.toString() ?: "—", color = tokens.primaryInk, fontSize = 56.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 56.sp)
                    Spacer(Modifier.width(8.dp))
                    Text("${metric.label} µg/m³ · Non-Gov Mean", color = tokens.secondaryInk, fontSize = 12.sp, modifier = Modifier.padding(bottom = 10.dp))
                }

                // 6-box Google Weather parity hourly strip
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    snapshot.hourly.forEachIndexed { idx, pt ->
                        val v = if (metric == MetricFocus.PM10) pt.pm10 else pt.pm25
                        val ptSev = severityFor(metric, v, tokens)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (idx == 0) tokens.tileActive else tokens.tileSurface)
                                .padding(vertical = 10.dp, horizontal = 4.dp)
                        ) {
                            Text(pt.timeLabel, color = if (idx == 0) tokens.primaryInk else tokens.secondaryInk, fontSize = 10.sp)
                            Spacer(Modifier.height(6.dp))
                            Box(Modifier.size(7.dp).clip(CircleShape).background(ptSev.fg))
                            Spacer(Modifier.height(6.dp))
                            Text(v.roundToInt().toString(), color = tokens.primaryInk, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Horizontal Source Range Bars
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Independent Non-Gov Sources", color = tokens.secondaryInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    val maxVal = snapshot.sources.maxOfOrNull {
                        when (metric) {
                            MetricFocus.PM25 -> it.pm25
                            MetricFocus.PM10 -> it.pm10
                            MetricFocus.PM1 -> it.pm1 ?: 0.0
                        }
                    }?.coerceAtLeast(150.0) ?: 300.0

                    snapshot.sources.forEach { src ->
                        val v = when (metric) {
                            MetricFocus.PM25 -> src.pm25
                            MetricFocus.PM10 -> src.pm10
                            MetricFocus.PM1 -> src.pm1
                        }
                        val barSev = severityFor(metric, v, tokens)
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column(modifier = Modifier.width(112.dp)) {
                                Text(src.shortName, color = tokens.primaryInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                Text(src.distanceLabel, color = tokens.mutedInk, fontSize = 10.sp, maxLines = 1)
                            }
                            Box(modifier = Modifier.weight(1f).height(8.dp).clip(CircleShape).background(tokens.tileSurface)) {
                                if (v != null) {
                                    Box(modifier = Modifier.fillMaxWidth((v / maxVal).toFloat().coerceIn(0.08f, 1f)).height(8.dp).clip(CircleShape).background(barSev.fg))
                                }
                            }
                            Text(v?.let { String.format("%.1f", it) } ?: "N/A", color = if (v != null) tokens.primaryInk else tokens.mutedInk, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(42.dp))
                        }
                    }
                }
            }
        }

        ExpressiveShapesRow(snapshot, onSelectMetric)
    }
}

@Composable
fun ExpressiveShapesRow(snapshot: ZoneSnapshot, onSelectMetric: (MetricFocus) -> Unit) {
    val tokens = LocalAirTokens.current
    val scallopShape = GenericShape { size, _ ->
        val cx = size.width / 2f; val cy = size.height / 2f
        val baseR = size.minDimension * 0.45f; val amp = size.minDimension * 0.045f
        for (i in 0..180) {
            val theta = (2.0 * PI * i) / 180
            val r = baseR + amp * cos(12 * theta).toFloat()
            val x = cx + r * cos(theta).toFloat(); val y = cy + r * sin(theta).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
            modifier = Modifier
                .weight(1f)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(topStart = 58.dp, topEnd = 42.dp, bottomEnd = 56.dp, bottomStart = 44.dp))
                .background(tokens.tileSurface)
                .clickable { onSelectMetric(MetricFocus.PM25) }
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.align(Alignment.CenterStart)) {
                Text("PM 2.5 · Oval", color = tokens.secondaryInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Text(snapshot.consensusPm25.roundToInt().toString(), color = tokens.primaryInk, fontSize = 48.sp, fontWeight = FontWeight.ExtraBold)
                Text(snapshot.zone.shortName, color = tokens.secondaryInk, fontSize = 12.sp)
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .aspectRatio(1f)
                .clip(scallopShape)
                .background(tokens.widgetSurface)
                .clickable { onSelectMetric(MetricFocus.PM1) },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.clip(CircleShape).background(tokens.accentBlue).padding(horizontal = 10.dp, vertical = 3.dp)) {
                    Text("PM 1.0 Optical", color = tokens.accentBlueInk, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(6.dp))
                Text(snapshot.consensusPm1?.roundToInt()?.toString() ?: "—", color = tokens.primaryInk, fontSize = 42.sp, fontWeight = FontWeight.ExtraBold)
                Text("${snapshot.opticalNodeCount} laser nodes", color = tokens.secondaryInk, fontSize = 11.sp)
            }
        }
    }
}
