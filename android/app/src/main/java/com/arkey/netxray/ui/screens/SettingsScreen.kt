package com.arkey.netxray.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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

private enum class PickerDialogType {
    THEME, ACCENT, GRAPH_STYLE, SPEED_UNIT
}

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
    var showNavLabels by remember(settings) { mutableStateOf(settings.showNavLabels) }
    var hapticsEnabled by remember(settings) { mutableStateOf(settings.hapticsEnabled) }
    var activeDialog by remember { mutableStateOf<PickerDialogType?>(null) }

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
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                Text(
                    text = "Тема и акцент",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )

                SettingsPickerRow(
                    title = "Тема",
                    value = themeLabel(themeMode),
                    onClick = { activeDialog = PickerDialogType.THEME }
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                SettingsPickerRow(
                    title = "Акцентный цвет",
                    value = accentLabel(accentMode),
                    onClick = { activeDialog = PickerDialogType.ACCENT }
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                SettingsPickerRow(
                    title = "Стиль графика Ping",
                    value = graphStyleLabel(graphStyle),
                    onClick = { activeDialog = PickerDialogType.GRAPH_STYLE }
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                SettingsPickerRow(
                    title = "Единицы скорости",
                    value = speedUnitLabel(speedUnit),
                    onClick = { activeDialog = PickerDialogType.SPEED_UNIT }
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showNavLabels = !showNavLabels }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Показывать подписи в панели навигации",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(checked = showNavLabels, onCheckedChange = { showNavLabels = it })
                }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { hapticsEnabled = !hapticsEnabled }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Виброотклик",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(checked = hapticsEnabled, onCheckedChange = { hapticsEnabled = it })
                }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { keepScreenOn = !keepScreenOn }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Не гасить экран во время теста",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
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
                        keepScreenOn = keepScreenOn,
                        showNavLabels = showNavLabels,
                        hapticsEnabled = hapticsEnabled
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
                    showNavLabels = def.showNavLabels
                    hapticsEnabled = def.hapticsEnabled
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
                text = "v0.7.6-android-beta",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(92.dp))
    }

    when (activeDialog) {
        PickerDialogType.THEME -> OptionPickerDialog(
            title = "Тема",
            options = ThemeMode.entries.map { it to themeLabel(it) },
            selected = themeMode,
            onSelect = { themeMode = it; activeDialog = null },
            onDismiss = { activeDialog = null }
        )

        PickerDialogType.ACCENT -> OptionPickerDialog(
            title = "Акцентный цвет",
            options = AccentMode.entries.map { it to accentLabel(it) },
            selected = accentMode,
            onSelect = { accentMode = it; activeDialog = null },
            onDismiss = { activeDialog = null }
        )

        PickerDialogType.GRAPH_STYLE -> OptionPickerDialog(
            title = "Стиль графика Ping",
            options = GraphStyle.entries.map { it to graphStyleLabel(it) },
            selected = graphStyle,
            onSelect = { graphStyle = it; activeDialog = null },
            onDismiss = { activeDialog = null }
        )

        PickerDialogType.SPEED_UNIT -> OptionPickerDialog(
            title = "Единицы скорости",
            options = SpeedUnit.entries.map { it to speedUnitLabel(it) },
            selected = speedUnit,
            onSelect = { speedUnit = it; activeDialog = null },
            onDismiss = { activeDialog = null }
        )

        null -> Unit
    }
}

@Composable
private fun SettingsPickerRow(
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun <T> OptionPickerDialog(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                options.forEach { (item, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(item) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = item == selected,
                            onClick = { onSelect(item) }
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрыть")
            }
        }
    )
}

private fun themeLabel(mode: ThemeMode): String = when (mode) {
    ThemeMode.SYSTEM -> "Авто"
    ThemeMode.LIGHT -> "Светлая"
    ThemeMode.DARK -> "Тёмная"
}

private fun accentLabel(mode: AccentMode): String = when (mode) {
    AccentMode.SYSTEM_DYNAMIC -> "Material You"
    AccentMode.BLUE -> "Синий"
    AccentMode.EMERALD -> "Изумруд"
    AccentMode.PURPLE -> "Фиолет"
    AccentMode.AMBER -> "Янтарь"
}

private fun graphStyleLabel(style: GraphStyle): String = when (style) {
    GraphStyle.AREA -> "Заливка"
    GraphStyle.LINE -> "Линия"
    GraphStyle.STEPS -> "Ступеньки"
}

private fun speedUnitLabel(unit: SpeedUnit): String = when (unit) {
    SpeedUnit.MBPS -> "Мбит/с"
    SpeedUnit.MB_PER_SEC -> "МБ/с"
    SpeedUnit.BOTH -> "Оба"
}
