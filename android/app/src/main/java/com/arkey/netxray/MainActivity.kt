package com.arkey.netxray

import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arkey.netxray.data.SettingsStore
import com.arkey.netxray.model.AppTab
import com.arkey.netxray.model.LogItem
import com.arkey.netxray.model.NetXraySettings
import com.arkey.netxray.model.NetXrayUiState
import com.arkey.netxray.model.ThemeMode
import com.arkey.netxray.network.NetworkEngine
import com.arkey.netxray.ui.components.GalaxyFloatingBar
import com.arkey.netxray.ui.screens.LogsScreen
import com.arkey.netxray.ui.screens.SettingsScreen
import com.arkey.netxray.ui.screens.XrayScreen
import com.arkey.netxray.ui.theme.NetXrayTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val store = SettingsStore(applicationContext)

        setContent {
            val savedSettings by store.settingsFlow.collectAsStateWithLifecycle(initialValue = NetXraySettings())
            var uiState by remember { mutableStateOf(NetXrayUiState(settings = savedSettings)) }
            val scope = rememberCoroutineScope()
            val view = LocalView.current
            var activeJob by remember { mutableStateOf<Job?>(null) }
            var previousTabIndex by remember { mutableIntStateOf(AppTab.entries.indexOf(uiState.tab)) }

            LaunchedEffect(savedSettings) {
                uiState = uiState.copy(settings = savedSettings)
            }

            DisposableEffect(uiState.settings.keepScreenOn) {
                if (uiState.settings.keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
                onDispose { window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
            }

            val systemDark = isSystemInDarkTheme()
            val isDark = when (uiState.settings.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
            }

            DisposableEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    }
                )
                onDispose {}
            }

            fun vibrate(constant: Int = HapticFeedbackConstants.KEYBOARD_TAP) {
                if (uiState.settings.hapticsEnabled) {
                    view.performHapticFeedback(constant)
                }
            }

            fun nowTime(): String = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())

            fun appendLog(cat: String, msg: String, alsoSummary: Boolean = false) {
                val t = nowTime()
                val nextLogs = (listOf(LogItem(t, cat, msg)) + uiState.logs).take(500)
                val nextSummary = if (alsoSummary) {
                    (uiState.summaryLines + "[$t]: $msg").takeLast(100)
                } else {
                    uiState.summaryLines
                }
                uiState = uiState.copy(logs = nextLogs, summaryLines = nextSummary)
            }

            fun stopAll() {
                activeJob?.cancel()
                activeJob = null
                vibrate(HapticFeedbackConstants.CONTEXT_CLICK)
                uiState = uiState.copy(
                    isRunningAny = false,
                    isPingRunning = false,
                    isSpeedRunning = false,
                    statusText = "Остановлено",
                    speedPhase = "Остановлено"
                )
                appendLog("NET", "Операция остановлена", alsoSummary = true)
            }

            fun resetMeasurementByPull() {
                scope.launch {
                    uiState = uiState.copy(isRefreshing = true)
                    activeJob?.cancel()
                    activeJob = null
                    vibrate(HapticFeedbackConstants.CONFIRM)
                    delay(180)
                    uiState = uiState.copy(
                        isRefreshing = false,
                        isRunningAny = false,
                        isPingRunning = false,
                        isSpeedRunning = false,
                        pingHistory = emptyList(),
                        avgPingMs = null,
                        maxPingMs = null,
                        jitterMs = null,
                        lossPercent = 0.0,
                        sentPackets = 0,
                        lostPackets = 0,
                        pingAlert = false,
                        lossAlert = false,
                        pingProgress = 0f,
                        speedPingMs = null,
                        downloadMbps = null,
                        uploadMbps = null,
                        speedPhase = "Ожидание запуска",
                        speedProgress = 0f,
                        statusText = "Готов к работе"
                    )
                    appendLog("NET", "Замер сброшен (обновление экрана)", alsoSummary = true)
                }
            }

            suspend fun runPingPhase(cfg: NetXraySettings): Pair<Double, Int> {
                val samples = mutableListOf<Double>()
                var sent = 0
                var lost = 0
                var lossStreak = 0

                uiState = uiState.copy(
                    isRunningAny = true,
                    isPingRunning = true,
                    pingHistory = emptyList(),
                    sentPackets = 0,
                    lostPackets = 0,
                    lossPercent = 0.0,
                    avgPingMs = null,
                    maxPingMs = null,
                    jitterMs = null,
                    pingAlert = false,
                    lossAlert = false,
                    pingProgress = 0f,
                    statusText = "Пинг: ${cfg.host}"
                )
                appendLog("NET", "Запуск пинг-теста (${cfg.host})", alsoSummary = true)

                for (i in 0 until cfg.packetCount) {
                    sent++
                    val probe = NetworkEngine.measurePingDetailed(cfg.host, timeoutMs = 2500)
                    val rtt = probe.rttMs
                    if (rtt != null) {
                        samples.add(rtt)
                        lossStreak = 0
                    } else {
                        lost++
                        lossStreak++
                        appendLog("ERR", "Пинг #${i + 1} неуспешен: ${probe.detail}")
                    }

                    val lossPct = (lost.toDouble() / sent) * 100.0
                    val avg = if (samples.isNotEmpty()) samples.average() else null
                    val max = samples.maxOrNull()
                    val jitter = NetworkEngine.calcJitterMs(samples)
                    val pingAlert = (avg ?: 0.0) > 50.0
                    val lossAlert = lossPct >= 0.1

                    uiState = uiState.copy(
                        pingHistory = samples.toList(),
                        sentPackets = sent,
                        lostPackets = lost,
                        lossPercent = lossPct,
                        avgPingMs = avg,
                        maxPingMs = max,
                        jitterMs = jitter,
                        pingAlert = pingAlert,
                        lossAlert = lossAlert,
                        pingProgress = (sent.toFloat() / cfg.packetCount.coerceAtLeast(1)).coerceIn(0f, 1f)
                    )

                    if (cfg.lossStreakStop > 0 && lossStreak >= cfg.lossStreakStop) {
                        vibrate(HapticFeedbackConstants.REJECT)
                        appendLog("ERR", "Авто-стоп: $lossStreak потерь подряд", alsoSummary = true)
                        break
                    }

                    if (i < cfg.packetCount - 1) {
                        delay(cfg.intervalMs.coerceIn(100, 60000).toLong())
                    }
                }

                val finalAvg = if (samples.isNotEmpty()) samples.average() else 0.0
                val finalLossPct = if (sent > 0) (lost.toDouble() / sent) * 100.0 else 0.0
                appendLog(
                    "NET",
                    "Пинг окончен: ср ${String.format(Locale.US, "%.1f", finalAvg)} мс, потери ${String.format(Locale.US, "%.1f", finalLossPct)}%",
                    alsoSummary = true
                )
                return finalAvg to lost
            }

            suspend fun runSpeedPhase(cfg: NetXraySettings): Double {
                uiState = uiState.copy(
                    isRunningAny = true,
                    isSpeedRunning = true,
                    speedProgress = 0f,
                    statusText = "Замер скорости",
                    speedPhase = "Шаг 1/3: замер пинга..."
                )
                appendLog("NET", "Запуск замера скорости", alsoSummary = true)

                val p = NetworkEngine.measurePingDetailed(cfg.host, timeoutMs = 2000).rttMs
                uiState = uiState.copy(speedPingMs = p, speedPhase = "Шаг 2/3: Download...")

                val down = NetworkEngine.runDownloadTest(cfg.speedDurationSec) { mbps, pct ->
                    uiState = uiState.copy(downloadMbps = mbps, speedProgress = pct * 0.5f)
                }

                uiState = uiState.copy(downloadMbps = down, speedPhase = "Шаг 3/3: Upload...", speedProgress = 0.5f)
                val up = NetworkEngine.runUploadTest(cfg.speedDurationSec) { mbps, pct ->
                    uiState = uiState.copy(uploadMbps = mbps, speedProgress = 0.5f + pct * 0.5f)
                }

                uiState = uiState.copy(
                    uploadMbps = up,
                    speedPhase = "Замер завершён",
                    speedProgress = 1f
                )
                appendLog(
                    "NET",
                    "Скорость: DL ${String.format(Locale.US, "%.1f", down)} / UL ${String.format(Locale.US, "%.1f", up)} Мбит/с",
                    alsoSummary = true
                )
                return down
            }

            NetXrayTheme(
                themeMode = uiState.settings.themeMode,
                accentMode = uiState.settings.accentMode
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    AnimatedContent(
                        targetState = uiState.tab,
                        label = "tab_transition",
                        transitionSpec = {
                            val currentIndex = AppTab.entries.indexOf(targetState)
                            val direction = if (currentIndex >= previousTabIndex) 1 else -1
                            previousTabIndex = currentIndex

                            (slideInHorizontally(
                                animationSpec = tween(260, easing = FastOutSlowInEasing)
                            ) { fullWidth -> direction * (fullWidth / 8) } + fadeIn(
                                animationSpec = tween(220, easing = FastOutSlowInEasing)
                            )) togetherWith (slideOutHorizontally(
                                animationSpec = tween(220, easing = FastOutSlowInEasing)
                            ) { fullWidth -> -direction * (fullWidth / 10) } + fadeOut(
                                animationSpec = tween(160, easing = FastOutSlowInEasing)
                            ))
                        }
                    ) { tab ->
                        when (tab) {
                            AppTab.XRAY -> XrayScreen(
                                state = uiState,
                                onStartAll = {
                                    activeJob?.cancel()
                                    vibrate(HapticFeedbackConstants.CONFIRM)
                                    activeJob = scope.launch {
                                        try {
                                            val cfg = uiState.settings
                                            val (avg, lost) = runPingPhase(cfg)
                                            val down = runSpeedPhase(cfg)

                                            val avgStr = String.format(Locale.US, "%.1f", avg)
                                            val downStr = String.format(Locale.US, "%.1f", down)
                                            val verdict = when {
                                                lost > 0 && down <= 80.0 ->
                                                    "Потери: $lost, DL: $downStr Мбит/с. ВНИМАНИЕ!"
                                                lost > 0 ->
                                                    "Потери: $lost. ВНИМАНИЕ! Есть потеря пакетов."
                                                avg > 50.0 ->
                                                    "Высокий пинг ($avgStr мс), DL: $downStr Мбит/с. ВНИМАНИЕ!"
                                                down <= 80.0 ->
                                                    "DL: $downStr Мбит/с. ВНИМАНИЕ! Низкая скорость."
                                                else ->
                                                    "Сеть в порядке (пинг $avgStr мс, потери 0, DL $downStr Мбит/с)"
                                            }
                                            appendLog("INFO", verdict, alsoSummary = true)
                                            vibrate(HapticFeedbackConstants.CONFIRM)
                                        } finally {
                                            uiState = uiState.copy(
                                                isRunningAny = false,
                                                isPingRunning = false,
                                                isSpeedRunning = false,
                                                statusText = "Готов к работе"
                                            )
                                        }
                                    }
                                },
                                onTogglePing = {
                                    if (uiState.isPingRunning) stopAll()
                                    else {
                                        activeJob?.cancel()
                                        vibrate(HapticFeedbackConstants.CONFIRM)
                                        activeJob = scope.launch {
                                            try {
                                                runPingPhase(uiState.settings)
                                                vibrate(HapticFeedbackConstants.CONFIRM)
                                            } finally {
                                                uiState = uiState.copy(
                                                    isRunningAny = false,
                                                    isPingRunning = false,
                                                    statusText = "Готов к работе"
                                                )
                                            }
                                        }
                                    }
                                },
                                onToggleSpeed = {
                                    if (uiState.isSpeedRunning) stopAll()
                                    else {
                                        activeJob?.cancel()
                                        vibrate(HapticFeedbackConstants.CONFIRM)
                                        activeJob = scope.launch {
                                            try {
                                                runSpeedPhase(uiState.settings)
                                                vibrate(HapticFeedbackConstants.CONFIRM)
                                            } finally {
                                                uiState = uiState.copy(
                                                    isRunningAny = false,
                                                    isSpeedRunning = false,
                                                    statusText = "Готов к работе"
                                                )
                                            }
                                        }
                                    }
                                },
                                onStopAll = ::stopAll,
                                onRefreshReset = ::resetMeasurementByPull
                            )

                            AppTab.SETTINGS -> SettingsScreen(
                                settings = uiState.settings,
                                onSave = { updated ->
                                    scope.launch {
                                        store.save(updated)
                                        vibrate(HapticFeedbackConstants.CONFIRM)
                                        uiState = uiState.copy(settings = updated, statusText = "Сохранено")
                                        appendLog("INFO", "Настройки сохранены (${updated.host}, ${updated.accentMode})")
                                    }
                                }
                            )

                            AppTab.LOGS -> LogsScreen(
                                logs = uiState.logs,
                                onClear = {
                                    vibrate(HapticFeedbackConstants.CONTEXT_CLICK)
                                    uiState = uiState.copy(logs = emptyList(), summaryLines = emptyList())
                                }
                            )
                        }
                    }

                    GalaxyFloatingBar(
                        currentTab = uiState.tab,
                        showLabels = uiState.settings.showNavLabels,
                        onSelect = { tab ->
                            vibrate(HapticFeedbackConstants.KEYBOARD_TAP)
                            uiState = uiState.copy(tab = tab)
                        },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }
    }
}
