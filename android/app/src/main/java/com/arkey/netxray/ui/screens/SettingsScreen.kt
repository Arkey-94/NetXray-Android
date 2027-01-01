package com.arkey.netxray.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arkey.netxray.model.AccentMode
import com.arkey.netxray.model.GraphStyle
import com.arkey.netxray.model.NetXraySettings
import com.arkey.netxray.model.SpeedUnit
import com.arkey.netxray.model.ThemeMode

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: NetXraySettings,
    onSave: (NetXraySettings) -> Unit,
    modifier: Modifier = Modifier
) {
    var draft by remember(settings) { mutableStateOf(settings) }
    var hostText by remember(settings.host) { mutableStateOf(settings.host) }
    var countText by remember(settings.packetCount) { mutableStateOf(settings.packetCount.toString()) }
    var intervalText by remember(settings.intervalMs) { mutableStateOf(settings.intervalMs.toString()) }
    var streakText by remember(settings.lossStreakStop) { mutableStateOf(settings.lossStreakStop.toString()) }
    var speedSecText by remember(settings.speedDurationSec) { mutableStateOf(settings.speedDurationSec.toString()) }
    var savedBanner by remember { mutableStateOf(false) }

    LaunchedEffect(savedBanner) {
        if (savedBanner) {
            kotlinx.coroutines.delay(2000)
            savedBanner = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Настройки", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)

        // Пинг и авто-стоп
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Пинг и авто-стоп", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = hostText,
                    onValueChange = { hostText = it },
                    label = { Text("Цель (хост или IP)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = countText,
                        onValueChange = { countText = it.filter(Char::isDigit) },
                        label = { Text("Пакетов") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = intervalText,
                        onValueChange = { intervalText = it.filter(Char::isDigit) },
                        label = { Text("Интервал, мс") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = streakText,
                        onValueChange = { streakText = it.filter(Char::isDigit) },
                        label = { Text("Стоп при потерях подряд") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = speedSecText,
                        onValueChange = { speedSecText = it.filter(Char::isDigit) },
                        label = { Text("Speedtest, сек") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Тема и акценты
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Тема и акцент", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)

                Text("Тема", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        ThemeMode.SYSTEM to "Авто (система)",
                        ThemeMode.LIGHT to "Светлая",
                        ThemeMode.DARK to "Тёмная"
                    ).forEach { (mode, title) ->
                        FilterChip(
                            selected = draft.themeMode == mode,
                            onClick = { draft = draft.copy(themeMode = mode) },
                            label = { Text(title) }
                        )
                    }
                }

                Text("Акцентный цвет", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        AccentMode.SYSTEM_DYNAMIC to "Системный (Material You)",
                        AccentMode.BLUE to "Синий",
                        AccentMode.EMERALD to "Изумрудный",
                        AccentMode.PURPLE to "Фиолетовый",
                        AccentMode.AMBER to "Янтарный"
                    ).forEach { (mode, title) ->
                        FilterChip(
                            selected = draft.accentMode == mode,
                            onClick = { draft = draft.copy(accentMode = mode) },
                            label = { Text(title) }
                        )
                    }
                }

                Text("Стиль графика Ping", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        GraphStyle.AREA to "Заливка",
                        GraphStyle.LINE to "Линия",
                        GraphStyle.STEPS to "Ступеньки"
                    ).forEach { (style, title) ->
                        FilterChip(
                            selected = draft.graphStyle == style,
                            onClick = { draft = draft.copy(graphStyle = style) },
                            label = { Text(title) }
                        )
                    }
                }

                Text("Единицы скорости", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        SpeedUnit.MBPS to "Мбит/с",
                        SpeedUnit.MB_PER_SEC to "МБ/с",
                        SpeedUnit.BOTH to "Оба"
                    ).forEach { (unit, title) ->
                        FilterChip(
                            selected = draft.speedUnit == unit,
                            onClick = { draft = draft.copy(speedUnit = unit) },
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
                    Switch(
                        checked = draft.keepScreenOn,
                        onCheckedChange = { draft = draft.copy(keepScreenOn = it) }
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = {
                    val updated = draft.copy(
                        host = hostText.ifBlank { "yandex.ru" }.trim(),
                        packetCount = (countText.toIntOrNull() ?: 100).coerceIn(1, 5000),
                        intervalMs = (intervalText.toIntOrNull() ?: 1000).coerceIn(100, 60000),
                        lossStreakStop = (streakText.toIntOrNull() ?: 5).coerceIn(0, 1000),
                        speedDurationSec = (speedSecText.toIntOrNull() ?: 15).coerceIn(5, 60)
                    )
                    draft = updated
                    onSave(updated)
                    savedBanner = true
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (savedBanner) "Сохранено" else "Сохранить")
            }

            OutlinedButton(
                onClick = {
                    val def = NetXraySettings()
                    draft = def
                    hostText = def.host
                    countText = def.packetCount.toString()
                    intervalText = def.intervalMs.toString()
                    streakText = def.lossStreakStop.toString()
                    speedSecText = def.speedDurationSec.toString()
                    onSave(def)
                    savedBanner = true
                }
            ) {
                Text("Сброс")
            }
        }

        Spacer(Modifier.height(84.dp))
    }
}
