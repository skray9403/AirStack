package com.airstack.aqi.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airstack.aqi.data.MetricFocus
import com.airstack.aqi.data.ZoneSnapshot
import com.airstack.aqi.ui.theme.LocalAirTokens
import com.airstack.aqi.ui.theme.severityFor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ExpressiveDashboardView(
    snapshot: ZoneSnapshot,
    metric: MetricFocus,
    onSelectMetric: (MetricFocus) -> Unit
) {
    val tokens = LocalAirTokens.current
    val hero = snapshot.valueFor(metric)
    val sev = severityFor(metric, hero, tokens)

    Surface(
        shape = RoundedCornerShape(30.dp),
        color = tokens.widgetSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(snapshot.zone.displayName, color = tokens.primaryInk, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("${snapshot.tempC}°C · ${snapshot.humidityPct}% RH · ${snapshot.windKmh} km/h", color = tokens.secondaryInk, fontSize = 11.sp)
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
                Spacer(Modifier.width(8.dp))
                Text("${metric.label} µg/m³ · Non-Gov Mean", color = tokens.secondaryInk, fontSize = 12.sp, modifier = Modifier.padding(bottom = 10.dp))
            }

            // 6-box Pixel Weather hourly strip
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

            // Independent Non-Gov Source Range Bars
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.width(112.dp)) {
                            Text(src.shortName, color = tokens.primaryInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            Text(src.distanceLabel, color = tokens.mutedInk, fontSize = 10.sp, maxLines = 1)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(tokens.tileSurface)
                        ) {
                            if (v != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth((v / maxVal).toFloat().coerceIn(0.08f, 1f))
                                        .height(8.dp)
                                        .clip(CircleShape)
                                        .background(barSev.fg)
                                )
                            }
                        }
                        Text(
                            text = v?.let { String.format("%.1f", it) } ?: "N/A",
                            color = if (v != null) tokens.primaryInk else tokens.mutedInk,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(42.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExpressiveShapesView(
    snapshot: ZoneSnapshot,
    onSelectMetric: (MetricFocus) -> Unit
) {
    val tokens = LocalAirTokens.current
    val scallopShape = GenericShape { size, _ ->
        val cx = size.width / 2f
        val cy = size.height / 2f
        val baseR = size.minDimension * 0.45f
        val amp = size.minDimension * 0.045f
        val lobes = 12
        val steps = 180
        for (i in 0..steps) {
            val theta = (2.0 * PI * i) / steps
            val r = baseR + amp * cos(lobes * theta).toFloat()
            val x = cx + r * cos(theta).toFloat()
            val y = cy + r * sin(theta).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 4x1 At a Glance Pill
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = tokens.widgetSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("${snapshot.zone.displayName} · Non-Gov", color = tokens.primaryInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "PM2.5 ${snapshot.consensusPm25.roundToInt()} · PM10 ${snapshot.consensusPm10.roundToInt()} · PM1 ${snapshot.consensusPm1?.roundToInt() ?: "—"} µg/m³",
                        color = tokens.secondaryInk,
                        fontSize = 12.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(tokens.tileSurface)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text("${snapshot.tempC.roundToInt()}°C", color = tokens.primaryInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 2x2 Pebble (PM2.5) + 12-Lobe Scallop (PM1.0)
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
                    Text("PM 2.5", color = tokens.secondaryInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        snapshot.consensusPm25.roundToInt().toString(),
                        color = tokens.primaryInk,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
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
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(tokens.accentBlue)
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text("PM 1.0 Optical", color = tokens.accentBlueInk, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        snapshot.consensusPm1?.roundToInt()?.toString() ?: "—",
                        color = tokens.primaryInk,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text("${snapshot.opticalNodeCount} laser nodes", color = tokens.secondaryInk, fontSize = 11.sp)
                }
            }
        }
    }
}
