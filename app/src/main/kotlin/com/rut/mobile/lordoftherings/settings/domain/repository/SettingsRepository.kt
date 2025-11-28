package com.rut.mobile.lordoftherings.settings.domain.repository

import com.rut.mobile.lordoftherings.settings.domain.model.AppLanguage
import com.rut.mobile.lordoftherings.settings.domain.model.FontSizeOption
import com.rut.mobile.lordoftherings.settings.domain.model.Settings
import com.rut.mobile.lordoftherings.settings.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settingsFlow: Flow<Settings>

    suspend fun setUserName(value: String)

    suspend fun setEmail(value: String)

    suspend fun setNotifications(enabled: Boolean)

    suspend fun setTheme(mode: ThemeMode)

    suspend fun setAppLanguage(language: AppLanguage)

    suspend fun setFontSize(fontSize: FontSizeOption)

    suspend fun setBackupFileName(value: String)

    suspend fun updatePassword(newPassword: String)

    suspend fun getPassword(): String?
}
