package com.lichvannien.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_prefs")

data class UserPreferences(
    val language: String = "vi", // Vietnamese default per user request!
    val startWeekOnMonday: Boolean = true,
)

class UserPrefs(private val context: Context) {
    private val keyLang = stringPreferencesKey("language")
    private val keyMonday = booleanPreferencesKey("start_week_on_monday")

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            language = prefs[keyLang] ?: "vi",
            startWeekOnMonday = prefs[keyMonday] ?: true,
        )
    }

    suspend fun setLanguage(lang: String) {
        context.dataStore.edit { it[keyLang] = if (lang == "en") "en" else "vi" }
    }

    suspend fun setStartWeekOnMonday(monday: Boolean) {
        context.dataStore.edit { it[keyMonday] = monday }
    }
}
