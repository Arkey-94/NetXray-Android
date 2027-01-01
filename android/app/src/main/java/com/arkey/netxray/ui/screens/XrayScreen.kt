package com.arkey.netxray.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.arkey.netxray.model.GraphStyle
import com.arkey.netxray.model.NetXrayUiState
import com.arkey.netxray.model.SpeedUnit
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun XrayScreen(
    state: NetXrayUiState,
    onStartAll: () -> Unit,
    onTogglePing: () -> Unit,
    onToggleSpeed: () -> Unit,
    onStopAll: () -> Unit,
    onRefreshReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val primary = MaterialTheme.colorScheme.primary
    val alertColor = Color(0xFFEF4444)
    val bottomClearance = 96.dp

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefreshReset,
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val viewportHeight = maxHeight

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "NetXray",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Built by Arkey",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = if (state.isRunningAny) onStopAll else onStartAll,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (state.isRunningAny) "СТОП" else "СТАРТ", fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("http://192.168.1.1/"))
                            context.startActivity(intent)
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Роутер", maxLines = 1)
                    }

                    Spacer(Modifier.weight(1f))

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHighest
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (state.isRunningAny) primary else Color(0xFF22C55E))
                            )
                            Text(
                                text = state.statusText,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (state.pingAlert || state.lossAlert)
                                Modifier.border(1.dp, alertColor, RoundedCornerShape(16.dp))
                            else Modifier
                        )
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Ping & Jitter • ${state.settings.host}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = onTogglePing,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(if (state.isPingRunning) "Стоп" else "Старт пинга", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            MetricTile(
                                title = "Пинг ср/макс",
                                value = if (state.avgPingMs != null) "${fmt1(state.avgPingMs)}/${fmt1(state.maxPingMs ?: 0.0)}" else "—",
                                highlight = state.pingAlert,
                                modifier = Modifier.weight(1f)
                            )
                            MetricTile(
                                title = "Jitter",
                                value = state.jitterMs?.let { "${fmt1(it)} мс" } ?: "—",
                                highlight = false,
                                modifier = Modifier.weight(1f)
                            )
                            MetricTile(
                                title = "Потери",
                                value = "${fmt1(state.lossPercent)}% (${state.sentPackets}/${state.settings.packetCount})",
                                highlight = state.lossAlert,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        LinearProgressIndicator(
                            progress = { state.pingProgress.coerceIn(0f, 1f) },
                            color = if (state.pingAlert || state.lossAlert) alertColor else primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape)
                        )

                        PingGraphCanvas(
                            values = state.pingHistory,
                            style = state.settings.graphStyle,
                            strokeColor = if (state.pingAlert || state.lossAlert) alertColor else primary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f))
                        )
                    }
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Замер скорости",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = onToggleSpeed,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(if (state.isSpeedRunning) "Стоп" else "Начать замер", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            MetricTile(
                                title = "Пинг",
                                value = state.speedPingMs?.let { "${fmt1(it)} мс" } ?: "—",
                                highlight = false,
                                modifier = Modifier.weight(1f)
                            )
                            MetricTile(
                                title = "Download",
                                value = state.downloadMbps?.let { formatSpeed(it, state.settings.speedUnit) } ?: "—",
                                highlight = false,
                                valueColor = Color(0xFF22C55E),
                                modifier = Modifier.weight(1f)
                            )
                            MetricTile(
                                title = "Upload",
                                value = state.uploadMbps?.let { formatSpeed(it, state.settings.speedUnit) } ?: "—",
                                highlight = false,
                                valueColor = Color(0xFFA855F7),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = state.speedPhase,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${(state.speedProgress.coerceIn(0f, 1f) * 100f).roundToInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF22C55E)
                                )
                            }
                            LinearProgressIndicator(
                                progress = { state.speedProgress.coerceIn(0f, 1f) },
                                color = Color(0xFF22C55E),
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }
                }

                val minSummaryHeight = (viewportHeight - 440.dp - bottomClearance).coerceAtLeast(110.dp)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = minSummaryHeight)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Сводка", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                            TextButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(
                                        ClipData.newPlainText("NetXray Summary", state.summaryLines.joinToString("\n"))
                                    )
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Text("Копировать", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Text(
                            text = state.summaryLines.takeLast(12).reversed().joinToString("\n"),
                            style = MaterialTheme.typography.bodySmall,
                            overflow = TextOverflow.Clip
                        )
                    }
                }

                Spacer(Modifier.height(bottomClearance))
            }
        }
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    highlight: Boolean,
    modifier: Modifier = Modifier,
    valueColor: Color? = null
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f),
        modifier = modifier.then(
            if (highlight) Modifier.border(1.dp, Color(0xFFEF4444), RoundedCornerShape(10.dp)) else Modifier
        )
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (highlight) Color(0xFFEF4444) else (valueColor ?: MaterialTheme.colorScheme.onSurface),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PingGraphCanvas(
    values: List<Double>,
    style: GraphStyle,
    strokeColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (values.isEmpty()) return@Canvas
        val maxVal = (values.maxOrNull() ?: 10.0).coerceAtLeast(10.0) * 1.2
        val stepX = if (values.size == 1) 0f else size.width / (values.size - 1)

        listOf(0.2f, 0.5f, 0.85f).forEach { frac ->
            val y = size.height * frac
            drawLine(Color.White.copy(alpha = 0.1f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        }

        val linePath = Path()
        val areaPath = Path()
        values.forEachIndexed { idx, v ->
            val x = if (values.size == 1) size.width / 2f else idx * stepX
            val y = (size.height * (1.0 - (v / maxVal).coerceIn(0.0, 1.0))).toFloat()
            if (idx == 0) {
                linePath.moveTo(x, y)
                areaPath.moveTo(x, size.height)
                areaPath.lineTo(x, y)
            } else {
                if (style == GraphStyle.STEPS) {
                    val prevY = (size.height * (1.0 - (values[idx - 1] / maxVal).coerceIn(0.0, 1.0))).toFloat()
                    linePath.lineTo(x, prevY)
                    areaPath.lineTo(x, prevY)
                }
                linePath.lineTo(x, y)
                areaPath.lineTo(x, y)
            }
        }

        if (style == GraphStyle.AREA && values.isNotEmpty()) {
            val lastX = if (values.size == 1) size.width / 2f else (values.size - 1) * stepX
            areaPath.lineTo(lastX, size.height)
            areaPath.close()
            drawPath(areaPath, color = strokeColor.copy(alpha = 0.25f))
        }

        drawPath(linePath, color = strokeColor, style = Stroke(width = 3f, cap = StrokeCap.Round))
    }
}

private fun formatSpeed(mbps: Double, unit: SpeedUnit): String = when (unit) {
    SpeedUnit.MBPS -> "${fmt1(mbps)} Мбит/с"
    SpeedUnit.MB_PER_SEC -> "${fmt1(mbps / 8.0)} МБ/с"
    SpeedUnit.BOTH -> "${fmt1(mbps)} / ${fmt1(mbps / 8.0)} МБ"
}

private fun fmt1(value: Double): String = String.format(java.util.Locale.US, "%.1f", value)
