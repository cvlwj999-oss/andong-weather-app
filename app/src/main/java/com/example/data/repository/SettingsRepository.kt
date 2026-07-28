package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {
    private val dataStore = context.dataStore

    companion object {
        val HOURLY_NOTI_ENABLED = booleanPreferencesKey("hourly_noti_enabled")
        val NOTI_MINUTE = intPreferencesKey("noti_minute")
        val THRESHOLD_CAUTION = doublePreferencesKey("threshold_caution")
        val THRESHOLD_WARNING = doublePreferencesKey("threshold_warning")
        val THRESHOLD_DANGEROUS = doublePreferencesKey("threshold_dangerous")
        val THRESHOLD_VERY_DANGEROUS = doublePreferencesKey("threshold_very_dangerous")
        val NOTI_SOUND = booleanPreferencesKey("noti_sound")
        val NOTI_VIBRATION = booleanPreferencesKey("noti_vibration")
        val NIGHT_NOTI = booleanPreferencesKey("night_noti")
        val RESTART_AFTER_BOOT = booleanPreferencesKey("restart_after_boot")
    }

    val hourlyNotiEnabled: Flow<Boolean> = dataStore.data.map { it[HOURLY_NOTI_ENABLED] ?: true }
    val notiMinute: Flow<Int> = dataStore.data.map { it[NOTI_MINUTE] ?: 0 }
    val thresholdCaution: Flow<Double> = dataStore.data.map { it[THRESHOLD_CAUTION] ?: 31.0 }
    val thresholdWarning: Flow<Double> = dataStore.data.map { it[THRESHOLD_WARNING] ?: 33.0 }
    val thresholdDangerous: Flow<Double> = dataStore.data.map { it[THRESHOLD_DANGEROUS] ?: 35.0 }
    val thresholdVeryDangerous: Flow<Double> = dataStore.data.map { it[THRESHOLD_VERY_DANGEROUS] ?: 38.0 }
    val notiSound: Flow<Boolean> = dataStore.data.map { it[NOTI_SOUND] ?: true }
    val notiVibration: Flow<Boolean> = dataStore.data.map { it[NOTI_VIBRATION] ?: true }
    val nightNoti: Flow<Boolean> = dataStore.data.map { it[NIGHT_NOTI] ?: false }
    val restartAfterBoot: Flow<Boolean> = dataStore.data.map { it[RESTART_AFTER_BOOT] ?: true }

    suspend fun setHourlyNotiEnabled(enabled: Boolean) = dataStore.edit { it[HOURLY_NOTI_ENABLED] = enabled }
    suspend fun setNotiMinute(minute: Int) = dataStore.edit { it[NOTI_MINUTE] = minute }
    suspend fun setThresholds(caution: Double, warning: Double, dangerous: Double, veryDangerous: Double) {
        dataStore.edit {
            it[THRESHOLD_CAUTION] = caution
            it[THRESHOLD_WARNING] = warning
            it[THRESHOLD_DANGEROUS] = dangerous
            it[THRESHOLD_VERY_DANGEROUS] = veryDangerous
        }
    }
    suspend fun setNotiOptions(sound: Boolean, vibration: Boolean, night: Boolean, restart: Boolean) {
        dataStore.edit {
            it[NOTI_SOUND] = sound
            it[NOTI_VIBRATION] = vibration
            it[NIGHT_NOTI] = night
            it[RESTART_AFTER_BOOT] = restart
        }
    }
}
