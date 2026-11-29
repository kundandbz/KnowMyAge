package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "knowmyage_prefs")

class UserPreferencesRepository(private val context: Context) {

    private val KEY_THEME = stringPreferencesKey("theme_preference")
    private val KEY_BIRTHDATE_MILLIS = longPreferencesKey("saved_birthdate_utc_millis")

    val themePreferenceFlow: Flow<ThemePreference> = context.dataStore.data.map { prefs ->
        when (prefs[KEY_THEME]) {
            ThemePreference.LIGHT.name -> ThemePreference.LIGHT
            ThemePreference.DARK.name -> ThemePreference.DARK
            else -> ThemePreference.SYSTEM
        }
    }

    val savedBirthdateMillisFlow: Flow<Long?> = context.dataStore.data.map { prefs ->
        prefs[KEY_BIRTHDATE_MILLIS]
    }

    suspend fun setThemePreference(preference: ThemePreference) {
        context.dataStore.edit { prefs ->
            prefs[KEY_THEME] = preference.name
        }
    }

    suspend fun saveBirthdateUtcMillis(millis: Long) {
        context.dataStore.edit { prefs ->
            prefs[KEY_BIRTHDATE_MILLIS] = millis
        }
    }
}
