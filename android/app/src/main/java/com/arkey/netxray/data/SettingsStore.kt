package com.arkey.netxray.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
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

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "netxray_settings")

class SettingsStore(private val context: Context) {

    private object Keys {
        val HOST = stringPreferencesKey("host")
        val PACKET_COUNT = intPreferencesKey("packet_count")
        val INTERVAL_MS = intPreferencesKey("interval_ms")
        val LOSS_STREAK_STOP = intPreferencesKey("loss_streak_stop")
        val SPEED_DURATION_SEC = intPreferencesKey("speed_duration_sec")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_MODE = stringPreferencesKey("accent_mode")
        val SPEED_UNIT = stringPreferencesKey("speed_unit")
        val GRAPH_STYLE = stringPreferencesKey("graph_style")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val SHOW_NAV_LABELS = booleanPreferencesKey("show_nav_labels")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    }

    val settingsFlow: Flow<NetXraySettings> = context.dataStore.data.map { prefs ->
        NetXraySettings(
            host = prefs[Keys.HOST] ?: "yandex.ru",
            packetCount = prefs[Keys.PACKET_COUNT] ?: 100,
            intervalMs = prefs[Keys.INTERVAL_MS] ?: 1000,
            lossStreakStop = prefs[Keys.LOSS_STREAK_STOP] ?: 5,
            speedDurationSec = prefs[Keys.SPEED_DURATION_SEC] ?: 15,
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            accentMode = prefs[Keys.ACCENT_MODE]?.let { runCatching { AccentMode.valueOf(it) }.getOrNull() } ?: AccentMode.SYSTEM_DYNAMIC,
            speedUnit = prefs[Keys.SPEED_UNIT]?.let { runCatching { SpeedUnit.valueOf(it) }.getOrNull() } ?: SpeedUnit.MBPS,
            graphStyle = prefs[Keys.GRAPH_STYLE]?.let { runCatching { GraphStyle.valueOf(it) }.getOrNull() } ?: GraphStyle.AREA,
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: false,
            showNavLabels = prefs[Keys.SHOW_NAV_LABELS] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true
        )
    }

    suspend fun save(settings: NetXraySettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.HOST] = settings.host
            prefs[Keys.PACKET_COUNT] = settings.packetCount
            prefs[Keys.INTERVAL_MS] = settings.intervalMs
            prefs[Keys.LOSS_STREAK_STOP] = settings.lossStreakStop
            prefs[Keys.SPEED_DURATION_SEC] = settings.speedDurationSec
            prefs[Keys.THEME_MODE] = settings.themeMode.name
            prefs[Keys.ACCENT_MODE] = settings.accentMode.name
            prefs[Keys.SPEED_UNIT] = settings.speedUnit.name
            prefs[Keys.GRAPH_STYLE] = settings.graphStyle.name
            prefs[Keys.KEEP_SCREEN_ON] = settings.keepScreenOn
            prefs[Keys.SHOW_NAV_LABELS] = settings.showNavLabels
            prefs[Keys.HAPTICS_ENABLED] = settings.hapticsEnabled
        }
    }
}
