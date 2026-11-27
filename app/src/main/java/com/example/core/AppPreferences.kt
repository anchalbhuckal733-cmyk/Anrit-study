package com.example.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "anrit_prefs")

enum class AppLanguage(val code: String, val labelEn: String, val labelHi: String) {
    ENGLISH("EN", "English", "अंग्रेज़ी"),
    HINDI("HI", "Hindi", "हिन्दी")
}

class AppPreferences(private val context: Context) {
    private val keyLanguage = stringPreferencesKey("app_language")
    private val keyDailyNotifs = booleanPreferencesKey("daily_notifications")
    private val keyStudentName = stringPreferencesKey("student_name")

    val languageFlow: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        if (prefs[keyLanguage] == AppLanguage.HINDI.code) AppLanguage.HINDI else AppLanguage.ENGLISH
    }

    val dailyNotificationsFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[keyDailyNotifs] ?: false
    }

    val studentNameFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[keyStudentName] ?: "Student"
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[keyLanguage] = language.code }
    }

    suspend fun setDailyNotifications(enabled: Boolean) {
        context.dataStore.edit { it[keyDailyNotifs] = enabled }
    }

    suspend fun setStudentName(name: String) {
        context.dataStore.edit { it[keyStudentName] = name.ifBlank { "Student" } }
    }
}
