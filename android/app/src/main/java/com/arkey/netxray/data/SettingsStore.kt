package com.arkey.netxray.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.arkey.netxray.model.AccentMode
import com.arkey.netxray.model.GraphStyle
import com.arkey.netxray.model.NetXraySettings
import com.arkey.netxray.model.SpeedUnit
import com.arkey.netxray.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "netxray_settings")

class SettingsStore(private val context: Context) {

    private object Keys {
        val HOST = stringPreferencesKey("host")
        val PACKET_COUNT = intPreferencesKey("packet_count")
        val INTERVAL_MS = intPreferencesKey("interval_ms")
        val LOSS_STREAK_STOP = intPreferencesKey("loss_streak_stop")
        val SPEED_SEC = intPreferencesKey("speed_sec")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_MODE = stringPreferencesKey("accent_mode")
        val SPEED_UNIT = stringPreferencesKey("speed_unit")
        val GRAPH_STYLE = stringPreferencesKey("graph_style")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
    }

    val settingsFlow: Flow<NetXraySettings> = context.dataStore.data.map { prefs ->
        NetXraySettings(
            host = prefs[Keys.HOST] ?: "yandex.ru",
            packetCount = (prefs[Keys.PACKET_COUNT] ?: 100).coerceIn(1, 5000),
            intervalMs = (prefs[Keys.INTERVAL_MS] ?: 1000).coerceIn(100, 60000),
            lossStreakStop = (prefs[Keys.LOSS_STREAK_STOP] ?: 5).coerceIn(0, 1000),
            speedDurationSec = (prefs[Keys.SPEED_SEC] ?: 15).coerceIn(5, 60),
            themeMode = prefs[Keys.THEME_MODE].toEnum(ThemeMode.SYSTEM),
            accentMode = prefs[Keys.ACCENT_MODE].toEnum(AccentMode.SYSTEM_DYNAMIC),
            speedUnit = prefs[Keys.SPEED_UNIT].toEnum(SpeedUnit.MBPS),
            graphStyle = prefs[Keys.GRAPH_STYLE].toEnum(GraphStyle.AREA),
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: false
        )
    }

    suspend fun save(settings: NetXraySettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.HOST] = settings.host.ifBlank { "yandex.ru" }.trim()
            prefs[Keys.PACKET_COUNT] = settings.packetCount.coerceIn(1, 5000)
            prefs[Keys.INTERVAL_MS] = settings.intervalMs.coerceIn(100, 60000)
            prefs[Keys.LOSS_STREAK_STOP] = settings.lossStreakStop.coerceIn(0, 1000)
            prefs[Keys.SPEED_SEC] = settings.speedDurationSec.coerceIn(5, 60)
            prefs[Keys.THEME_MODE] = settings.themeMode.name
            prefs[Keys.ACCENT_MODE] = settings.accentMode.name
            prefs[Keys.SPEED_UNIT] = settings.speedUnit.name
            prefs[Keys.GRAPH_STYLE] = settings.graphStyle.name
            prefs[Keys.KEEP_SCREEN_ON] = settings.keepScreenOn
        }
    }

    private inline fun <reified T : Enum<T>> String?.toEnum(default: T): T =
        try { if (this == null) default else enumValueOf<T>(this) } catch (_: Exception) { default }
}
