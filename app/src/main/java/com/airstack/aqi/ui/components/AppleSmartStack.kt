package com.airstack.aqi.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.airstack.aqi.data.LocationZone
import com.airstack.aqi.data.MetricFocus
import com.airstack.aqi.data.StackModule
import com.airstack.aqi.data.StudyTaskItem
import com.airstack.aqi.data.TaskActionKind
import com.airstack.aqi.data.ZoneSnapshot
import com.airstack.aqi.ui.theme.LocalAirTokens
import com.airstack.aqi.ui.theme.severityFor
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

/**
 * Dynamic Apple-style vertically swipeable Smart Stack.
 * Renders whichever modules the user enabled & ordered in Mix & Match.
 */
@Composable
fun AppleSmartStack(
    modules: List<StackModule>,
    surajkund: ZoneSnapshot,
    delhi: ZoneSnapshot,
    dayTasks: List<StudyTaskItem>,
    selectedDate: String,
    activeMetric: MetricFocus,
    onSelectZone: (LocationZone) -> Unit,
    onToggleTask: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAirTokens.current
    val activeModules = if (modules.isEmpty()) listOf(StackModule.SURAJKUND_AQI) else modules
    val pagerState = rememberPagerState(pageCount = { activeModules.size })
    val scope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(264.dp)
    ) {
        VerticalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier
                .fillMaxSize()
                .padding(end = 18.dp)
        ) { page ->
            val module = activeModules[page]
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                .absoluteValue
                .coerceIn(0f, 1f)

            Surface(
                shape = RoundedCornerShape(30.dp),
                color = if (module == StackModule.HOURLY_CAMS) tokens.obsidianSurface else tokens.widgetSurface,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val scale = lerp(0.92f, 1f, 1f - pageOffset)
                        scaleX = scale
                        scaleY = scale
                        alpha = lerp(0.55f, 1f, 1f - pageOffset)
                    }
            ) {
                when (module) {
                    StackModule.SURAJKUND_AQI -> StackZoneCard(surajkund, activeMetric) { onSelectZone(LocationZone.SURAJKUND) }
                    StackModule.DELHI_AQI -> StackZoneCard(delhi, activeMetric) { onSelectZone(LocationZone.DELHI) }
                    StackModule.DAILY_CHECKLIST -> StackChecklistCard(selectedDate, dayTasks, onToggleTask)
                    StackModule.PM1_OPTICAL -> StackOpticalPm1Card(surajkund)
                    StackModule.HOURLY_CAMS -> StackHourlySparkCard(surajkund, activeMetric)
                }
            }
        }

        // Apple-style vertical edge pill indicators
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 2.dp)
        ) {
            repeat(activeModules.size) { index ->
                val selected = pagerState.currentPage == index
                val height by animateDpAsState(if (selected) 20.dp else 7.dp, label = "dotH")
                val color by animateColorAsState(
                    if (selected) tokens.accentBlue else tokens.mutedInk.copy(alpha = 0.45f),
                    label = "dotColor"
                )
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .height(height)
                        .clip(CircleShape)
                        .background(color)
                        .clickable { scope.launch { pagerState.animateScrollToPage(index) } }
                )
            }
        }
    }
}

@Composable
private fun StackChecklistCard(
    date: String,
    tasks: List<StudyTaskItem>,
    onToggleTask: (String) -> Unit
) {
    val tokens = LocalAirTokens.current
    val context = LocalContext.current
    val done = tasks.count { it.completed }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Study Checklist · $date", color = tokens.primaryInk, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("Tap checkbox to check · Tap title to open video/task", color = tokens.secondaryInk, fontSize = 10.sp)
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(tokens.mintBg)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("$done/${tasks.size}", color = tokens.mint, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            tasks.take(4).forEach { task ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(tokens.tileSurface)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(if (task.completed) tokens.mint else tokens.tileActive)
                            .clickable { onToggleTask(task.id) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (task.completed) {
                            Text("✓", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(
                        text = task.title,
                        color = if (task.completed) tokens.mutedInk else tokens.primaryInk,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None,
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(task.actionUrl)))
                                }
                            }
                    )
                    if (task.actionKind == TaskActionKind.YOUTUBE) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(tokens.coralBg)
                                .clickable {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(task.actionUrl)))
                                    }
                                }
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text("▶ YT", color = tokens.coral, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StackZoneCard(snapshot: ZoneSnapshot, metric: MetricFocus, onClick: () -> Unit) {
    val tokens = LocalAirTokens.current
    val hero = snapshot.valueFor(metric)
    val sev = severityFor(metric, hero, tokens)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onClick)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(snapshot.zone.displayName, color = tokens.primaryInk, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("Non-Gov Consensus · ${snapshot.updatedLabel}", color = tokens.secondaryInk, fontSize = 11.sp)
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(sev.bg)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(sev.label, color = sev.fg, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = hero?.roundToInt()?.toString() ?: "—",
                color = tokens.primaryInk,
                fontSize = 56.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 56.sp
            )
            Spacer(Modifier.width(6.dp))
            Text("${metric.label} µg/m³", color = tokens.secondaryInk, fontSize = 13.sp, modifier = Modifier.padding(bottom = 8.dp))
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniTriadChip("PM2.5", snapshot.consensusPm25.roundToInt().toString(), tokens.coral, Modifier.weight(1f))
            MiniTriadChip("PM10", snapshot.consensusPm10.roundToInt().toString(), tokens.amber, Modifier.weight(1f))
            MiniTriadChip("PM1.0", snapshot.consensusPm1?.roundToInt()?.toString() ?: "—", tokens.purple, Modifier.weight(1f))
        }
    }
}

@Composable
private fun StackOpticalPm1Card(snapshot: ZoneSnapshot) {
    val tokens = LocalAirTokens.current
    val optical = snapshot.sources.filter { it.pm1 != null }.take(3)

    Column(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.SpaceBetween) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("PM1.0 Optical Laser Nodes", color = tokens.primaryInk, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Box(modifier = Modifier.clip(CircleShape).background(tokens.purpleBg).padding(horizontal = 10.dp, vertical = 4.dp)) {
                Text("AirGradient", color = tokens.purple, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            optical.forEach { src ->
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(tokens.tileSurface).padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(src.shortName, color = tokens.primaryInk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(src.distanceLabel, color = tokens.secondaryInk, fontSize = 11.sp)
                    }
                    Text("${src.pm1?.roundToInt() ?: "—"} µg/m³", color = tokens.purple, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StackHourlySparkCard(snapshot: ZoneSnapshot, metric: MetricFocus) {
    val tokens = LocalAirTokens.current
    val values = snapshot.hourly.map { if (metric == MetricFocus.PM10) it.pm10 else it.pm25 }
    val lineColor = tokens.coral

    Column(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.SpaceBetween) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("CAMS Satellite 6h Curve", color = tokens.primaryInk, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(snapshot.zone.shortName, color = tokens.accentBlue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
            if (values.size < 2) return@Canvas
            val minV = (values.minOrNull() ?: 0.0) * 0.85
            val maxV = (values.maxOrNull() ?: 1.0) * 1.05
            val span = (maxV - minV).coerceAtLeast(1.0)
            val stepX = size.width / (values.size - 1)
            val pts = values.mapIndexed { i, v -> Offset(i * stepX, size.height - (((v - minV) / span).toFloat() * size.height)) }
            val linePath = Path().apply {
                moveTo(pts.first().x, pts.first().y)
                for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
            }
            val fillPath = Path().apply {
                addPath(linePath); lineTo(pts.last().x, size.height); lineTo(pts.first().x, size.height); close()
            }
            drawPath(fillPath, brush = Brush.verticalGradient(listOf(lineColor.copy(alpha = 0.28f), Color.Transparent)))
            drawPath(linePath, color = lineColor, style = Stroke(width = 5f, cap = StrokeCap.Round))
            drawCircle(color = lineColor, radius = 8f, center = pts.first())
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            snapshot.hourly.forEach { pt ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(pt.timeLabel, color = tokens.mutedInk, fontSize = 10.sp)
                    Text((if (metric == MetricFocus.PM10) pt.pm10 else pt.pm25).roundToInt().toString(), color = tokens.primaryInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun MiniTriadChip(label: String, value: String, dot: Color, modifier: Modifier = Modifier) {
    val tokens = LocalAirTokens.current
    Row(
        modifier = modifier.clip(RoundedCornerShape(16.dp)).background(tokens.tileSurface).padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(label, color = tokens.secondaryInk, fontSize = 10.sp, fontWeight = FontWeight.Medium)
            Text(value, color = tokens.primaryInk, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(dot))
    }
}
