package com.arkey.netxray.model

enum class AppTab(val label: String) {
    XRAY("Рентген"),
    SETTINGS("Настройки"),
    LOGS("Логи")
}

enum class ThemeMode { SYSTEM, LIGHT, DARK }
enum class AccentMode { SYSTEM_DYNAMIC, BLUE, EMERALD, PURPLE, AMBER }
enum class SpeedUnit { MBPS, MB_PER_SEC, BOTH }
enum class GraphStyle { AREA, LINE, STEPS }

data class NetXraySettings(
    val host: String = "yandex.ru",
    val packetCount: Int = 100,
    val intervalMs: Int = 1000,
    val lossStreakStop: Int = 5,
    val speedDurationSec: Int = 15,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentMode: AccentMode = AccentMode.SYSTEM_DYNAMIC,
    val speedUnit: SpeedUnit = SpeedUnit.MBPS,
    val graphStyle: GraphStyle = GraphStyle.AREA,
    val keepScreenOn: Boolean = false,
    val showNavLabels: Boolean = true,
    val hapticsEnabled: Boolean = true
)

data class LogItem(
    val timeText: String,
    val category: String, // INFO, NET, ERR
    val message: String
)

data class NetXrayUiState(
    val tab: AppTab = AppTab.XRAY,
    val settings: NetXraySettings = NetXraySettings(),
    val statusText: String = "Готов к работе",
    val isRunningAny: Boolean = false,
    val isPingRunning: Boolean = false,
    val isSpeedRunning: Boolean = false,
    val isRefreshing: Boolean = false,
    val pingHistory: List<Double> = emptyList(),
    val avgPingMs: Double? = null,
    val maxPingMs: Double? = null,
    val jitterMs: Double? = null,
    val lossPercent: Double = 0.0,
    val sentPackets: Int = 0,
    val lostPackets: Int = 0,
    val pingAlert: Boolean = false,
    val lossAlert: Boolean = false,
    val pingProgress: Float = 0f,
    val speedPingMs: Double? = null,
    val downloadMbps: Double? = null,
    val uploadMbps: Double? = null,
    val speedPhase: String = "Ожидание запуска",
    val speedProgress: Float = 0f,
    val summaryLines: List<String> = listOf("[00:00:00]: NetXray Android готов к работе"),
    val logs: List<LogItem> = emptyList()
)
