package com.rut.mobile.lordoftherings.settings.data.repository

import android.content.SharedPreferences
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.rut.mobile.lordoftherings.settings.domain.model.AppLanguage
import com.rut.mobile.lordoftherings.settings.domain.model.FontSizeOption
import com.rut.mobile.lordoftherings.settings.domain.model.Settings
import com.rut.mobile.lordoftherings.settings.domain.model.ThemeMode
import com.rut.mobile.lordoftherings.settings.domain.repository.SettingsRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class SettingsRepositoryImpl(
    private val sharedPreferences: SharedPreferences,
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    private val notificationsKey = booleanPreferencesKey("notifications_enabled")
    private val themeKey = stringPreferencesKey("theme_mode")
    private val languageKey = stringPreferencesKey("app_language")
    private val fontSizeKey = stringPreferencesKey("font_size")

    private val userNameKey = "user_name"
    private val emailKey = "email"
    private val backupNameKey = "backup_file_name"
    private val passwordKey = "local_password"

    private data class SharedPrefsSnapshot(
        val userName: String,
        val email: String,
        val backupFileName: String,
        val password: String?,
    )

    private data class DataStoreSnapshot(
        val notificationsEnabled: Boolean,
        val themeMode: ThemeMode,
        val appLanguage: AppLanguage,
        val fontSize: FontSizeOption,
    )

    private val sharedPrefsFlow: Flow<SharedPrefsSnapshot> =
        callbackFlow {
            val listener =
                SharedPreferences.OnSharedPreferenceChangeListener { prefs, key ->
                    if (key in setOf(userNameKey, emailKey, backupNameKey, passwordKey)) {
                        trySend(buildPrefsSnapshot(prefs))
                    }
                }
            sharedPreferences.registerOnSharedPreferenceChangeListener(listener)
            trySend(buildPrefsSnapshot(sharedPreferences))
            awaitClose { sharedPreferences.unregisterOnSharedPreferenceChangeListener(listener) }
        }

    private val dataStoreFlow: Flow<DataStoreSnapshot> =
        dataStore
            .data
            .catch { emit(emptyPreferences()) }
            .map { preferences ->
                DataStoreSnapshot(
                    notificationsEnabled = preferences[notificationsKey] ?: true,
                    themeMode = ThemeMode.entries.firstOrNull { it.name == preferences[themeKey] } ?: ThemeMode.SYSTEM,
                    appLanguage = AppLanguage.entries.firstOrNull { it.name == preferences[languageKey] } ?: AppLanguage.SYSTEM,
                    fontSize = FontSizeOption.entries.firstOrNull { it.name == preferences[fontSizeKey] } ?: FontSizeOption.MEDIUM,
                )
            }

    override val settingsFlow: Flow<Settings> =
        combine(sharedPrefsFlow, dataStoreFlow) { prefs, store ->
            Settings(
                userName = prefs.userName,
                email = prefs.email,
                notificationsEnabled = store.notificationsEnabled,
                themeMode = store.themeMode,
                appLanguage = store.appLanguage,
                fontSize = store.fontSize,
                backupFileName = prefs.backupFileName,
                password = prefs.password,
            )
        }

    override suspend fun setUserName(value: String) {
        sharedPreferences.edit().putString(userNameKey, value).apply()
    }

    override suspend fun setEmail(value: String) {
        sharedPreferences.edit().putString(emailKey, value).apply()
    }

    override suspend fun setNotifications(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[notificationsKey] = enabled
        }
    }

    override suspend fun setTheme(mode: ThemeMode) {
        dataStore.edit { prefs -> prefs[themeKey] = mode.name }
    }

    override suspend fun setAppLanguage(language: AppLanguage) {
        dataStore.edit { prefs -> prefs[languageKey] = language.name }
    }

    override suspend fun setFontSize(fontSize: FontSizeOption) {
        dataStore.edit { prefs -> prefs[fontSizeKey] = fontSize.name }
    }

    override suspend fun setBackupFileName(value: String) {
        sharedPreferences.edit().putString(backupNameKey, ensureTxtExtension(value)).apply()
    }

    override suspend fun updatePassword(newPassword: String) {
        sharedPreferences.edit().putString(passwordKey, newPassword).apply()
    }

    override suspend fun getPassword(): String? = sharedPreferences.getString(passwordKey, null)

    private fun buildPrefsSnapshot(prefs: SharedPreferences): SharedPrefsSnapshot =
        SharedPrefsSnapshot(
            userName = prefs.getString(userNameKey, Settings.DEFAULT_USER) ?: Settings.DEFAULT_USER,
            email = prefs.getString(emailKey, "") ?: "",
            backupFileName = ensureTxtExtension(prefs.getString(backupNameKey, Settings.DEFAULT_BACKUP_FILE) ?: Settings.DEFAULT_BACKUP_FILE),
            password = prefs.getString(passwordKey, null),
        )

    private fun ensureTxtExtension(value: String): String {
        val trimmed = value.trim().ifEmpty { Settings.DEFAULT_BACKUP_FILE }
        return if (trimmed.endsWith(".txt")) trimmed else "$trimmed.txt"
    }
}
