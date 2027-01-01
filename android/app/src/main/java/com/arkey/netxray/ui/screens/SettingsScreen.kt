package com.arkey.netxray.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.arkey.netxray.model.AccentMode
import com.arkey.netxray.model.GraphStyle
import com.arkey.netxray.model.NetXraySettings
import com.arkey.netxray.model.SpeedUnit
import com.arkey.netxray.model.ThemeMode

@Composable
fun SettingsScreen(
    settings: NetXraySettings,
    onSave: (NetXraySettings) -> Unit,
    modifier: Modifier = Modifier
) {
    var host by remember(settings) { mutableStateOf(settings.host) }
    var packets by remember(settings) { mutableStateOf(settings.packetCount.toString()) }
    var interval by remember(settings) { mutableStateOf(settings.intervalMs.toString()) }
    var lossStop by remember(settings) { mutableStateOf(settings.lossStreakStop.toString()) }
    var speedSec by remember(settings) { mutableStateOf(settings.speedDurationSec.toString()) }
    var themeMode by remember(settings) { mutableStateOf(settings.themeMode) }
    var accentMode by remember(settings) { mutableStateOf(settings.accentMode) }
    var speedUnit by remember(settings) { mutableStateOf(settings.speedUnit) }
    var graphStyle by remember(settings) { mutableStateOf(settings.graphStyle) }
    var keepScreenOn by remember(settings) { mutableStateOf(settings.keepScreenOn) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Настройки", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Пинг и авто-стоп", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = host,
                    onValueChange = { host = it },
                    label = { Text("Цель (хост или IP)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = packets,
                        onValueChange = { packets = it.filter(Char::isDigit) },
                        label = { Text("Пакетов") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = interval,
                        onValueChange = { interval = it.filter(Char::isDigit) },
                        label = { Text("Интервал, мс") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = lossStop,
                        onValueChange = { lossStop = it.filter(Char::isDigit) },
                        label = { Text("Стоп при потерях подряд") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = speedSec,
                        onValueChange = { speedSec = it.filter(Char::isDigit) },
                        label = { Text("Speedtest, сек") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Тема и акцент", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)

                Text("Тема", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        ThemeMode.SYSTEM to "Авто",
                        ThemeMode.LIGHT to "Светлая",
                        ThemeMode.DARK to "Тёмная"
                    ).forEach { (mode, title) ->
                        FilterChip(
                            selected = themeMode == mode,
                            onClick = { themeMode = mode },
                            label = { Text(title) }
                        )
                    }
                }

                Text("Акцентный цвет", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = accentMode == AccentMode.SYSTEM_DYNAMIC,
                        onClick = { accentMode = AccentMode.SYSTEM_DYNAMIC },
                        label = { Text("Material You") }
                    )
                    FilterChip(
                        selected = accentMode == AccentMode.BLUE,
                        onClick = { accentMode = AccentMode.BLUE },
                        label = { Text("Синий") }
                    )
                    FilterChip(
                        selected = accentMode == AccentMode.EMERALD,
                        onClick = { accentMode = AccentMode.EMERALD },
                        label = { Text("Изумруд") }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = accentMode == AccentMode.PURPLE,
                        onClick = { accentMode = AccentMode.PURPLE },
                        label = { Text("Фиолет") }
                    )
                    FilterChip(
                        selected = accentMode == AccentMode.AMBER,
                        onClick = { accentMode = AccentMode.AMBER },
                        label = { Text("Янтарь") }
                    )
                }

                Text("Стиль графика Ping", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        GraphStyle.AREA to "Заливка",
                        GraphStyle.LINE to "Линия",
                        GraphStyle.STEPS to "Ступеньки"
                    ).forEach { (st, title) ->
                        FilterChip(
                            selected = graphStyle == st,
                            onClick = { graphStyle = st },
                            label = { Text(title) }
                        )
                    }
                }

                Text("Единицы скорости", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        SpeedUnit.MBPS to "Мбит/с",
                        SpeedUnit.MB_PER_SEC to "МБ/с",
                        SpeedUnit.BOTH to "Оба"
                    ).forEach { (u, title) ->
                        FilterChip(
                            selected = speedUnit == u,
                            onClick = { speedUnit = u },
                            label = { Text(title) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Не гасить экран во время теста", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = keepScreenOn, onCheckedChange = { keepScreenOn = it })
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = {
                    val updated = NetXraySettings(
                        host = host.trim().ifEmpty { "yandex.ru" },
                        packetCount = packets.toIntOrNull()?.coerceIn(1, 5000) ?: 100,
                        intervalMs = interval.toIntOrNull()?.coerceIn(100, 60000) ?: 1000,
                        lossStreakStop = lossStop.toIntOrNull()?.coerceIn(0, 500) ?: 5,
                        speedDurationSec = speedSec.toIntOrNull()?.coerceIn(5, 60) ?: 15,
                        themeMode = themeMode,
                        accentMode = accentMode,
                        speedUnit = speedUnit,
                        graphStyle = graphStyle,
                        keepScreenOn = keepScreenOn
                    )
                    onSave(updated)
                },
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("Сохранить")
            }

            OutlinedButton(
                onClick = {
                    val def = NetXraySettings()
                    host = def.host
                    packets = def.packetCount.toString()
                    interval = def.intervalMs.toString()
                    lossStop = def.lossStreakStop.toString()
                    speedSec = def.speedDurationSec.toString()
                    themeMode = def.themeMode
                    accentMode = def.accentMode
                    speedUnit = def.speedUnit
                    graphStyle = def.graphStyle
                    keepScreenOn = def.keepScreenOn
                    onSave(def)
                },
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                Text("Сброс")
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "Built by Arkey",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Text(
                text = "v0.7.2-android-beta",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(92.dp))
    }
}
