package com.skywatch.app.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.preferences by preferencesDataStore(name = "skywatch_settings")

class SkyWatchSettingsStore(private val context: Context) {
    private val notificationsKey = booleanPreferencesKey("notifications_enabled")
    private val latitudeKey = doublePreferencesKey("latitude")
    private val longitudeKey = doublePreferencesKey("longitude")
    val notificationsEnabled = context.preferences.data.map { it[notificationsKey] ?: false }
    val savedLocation = context.preferences.data.map { prefs ->
        val lat = prefs[latitudeKey]; val lon = prefs[longitudeKey]
        if (lat != null && lon != null) "$lat, $lon" else null
    }
    suspend fun setNotificationsEnabled(enabled: Boolean) { context.preferences.edit { it[notificationsKey] = enabled } }
    suspend fun saveLocation(latitude: Double, longitude: Double) {
        context.preferences.edit { it[latitudeKey] = latitude; it[longitudeKey] = longitude }
    }
}
