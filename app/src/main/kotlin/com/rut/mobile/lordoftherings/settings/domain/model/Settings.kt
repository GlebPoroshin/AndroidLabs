package com.rut.mobile.lordoftherings.settings.domain.model

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

enum class AppLanguage {
    SYSTEM,
    RU,
    EN,
}

enum class FontSizeOption {
    SMALL,
    MEDIUM,
    LARGE,
}

fun ThemeMode.resolveDarkTheme(isSystemDark: Boolean): Boolean =
    when (this) {
        ThemeMode.SYSTEM -> isSystemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

fun FontSizeOption.scaleFactor(): Float =
    when (this) {
        FontSizeOption.SMALL -> 0.9f
        FontSizeOption.MEDIUM -> 1f
        FontSizeOption.LARGE -> 1.15f
    }

data class Settings(
    val userName: String = DEFAULT_USER,
    val email: String = "",
    val notificationsEnabled: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val appLanguage: AppLanguage = AppLanguage.SYSTEM,
    val fontSize: FontSizeOption = FontSizeOption.MEDIUM,
    val backupFileName: String = DEFAULT_BACKUP_FILE,
    val password: String? = null,
) {
    companion object {
        const val DEFAULT_USER = "User"
        const val DEFAULT_BACKUP_FILE = "backup_932001.txt"
    }
}
