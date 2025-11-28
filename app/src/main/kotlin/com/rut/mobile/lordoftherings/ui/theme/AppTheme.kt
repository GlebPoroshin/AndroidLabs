package com.rut.mobile.lordoftherings.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.rut.mobile.lordoftherings.settings.domain.model.Settings
import com.rut.mobile.lordoftherings.settings.domain.model.scaleFactor
import com.rut.mobile.lordoftherings.settings.domain.model.resolveDarkTheme
import com.rut.mobile.lordoftherings.settings.domain.repository.SettingsRepository
import org.koin.compose.koinInject

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val settingsRepository: SettingsRepository = koinInject()
    val settings by settingsRepository.settingsFlow.collectAsState(initial = Settings())
    val darkTheme = settings.themeMode.resolveDarkTheme(isSystemInDarkTheme())
    val fontScale = settings.fontSize.scaleFactor()

    LordOfTheRingsTheme(darkTheme = darkTheme, fontScale = fontScale, content = content)
}
