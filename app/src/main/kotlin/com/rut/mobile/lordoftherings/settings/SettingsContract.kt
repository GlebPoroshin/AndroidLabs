package com.rut.mobile.lordoftherings.settings

import com.rut.mobile.lordoftherings.common.mvi.UiAction
import com.rut.mobile.lordoftherings.common.mvi.UiEvent
import com.rut.mobile.lordoftherings.common.mvi.UiState
import com.rut.mobile.lordoftherings.settings.domain.model.AppLanguage
import com.rut.mobile.lordoftherings.settings.domain.model.FontSizeOption
import com.rut.mobile.lordoftherings.settings.domain.model.Settings
import com.rut.mobile.lordoftherings.settings.domain.model.ThemeMode

data class SettingsUiState(
    val userName: String = Settings.DEFAULT_USER,
    val email: String = "",
    val notificationsEnabled: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val appLanguage: AppLanguage = AppLanguage.SYSTEM,
    val fontSize: FontSizeOption = FontSizeOption.MEDIUM,
    val backupFileName: String = Settings.DEFAULT_BACKUP_FILE,
    val backupExternalInfo: BackupInfoUi = BackupInfoUi(isExternal = true),
    val backupInternalInfo: BackupInfoUi = BackupInfoUi(isExternal = false),
    val oldPassword: String = "",
    val newPassword: String = "",
    val isBackupInProgress: Boolean = false,
    val isDeleteInProgress: Boolean = false,
    val isRestoreInProgress: Boolean = false,
    val storagePermissionGranted: Boolean = StoragePermissionHelper.requiredPermissions().isEmpty(),
    val pendingBackupAction: BackupAction? = null,
) : UiState {
    val isBusy: Boolean get() = isBackupInProgress || isDeleteInProgress || isRestoreInProgress
}

data class BackupInfoUi(
    val exists: Boolean = false,
    val path: String? = null,
    val sizeLabel: String = "—",
    val lastModifiedLabel: String = "—",
    val isExternal: Boolean,
) {
    val title: String = if (isExternal) "External" else "Internal copy"
}

enum class BackupAction {
    CREATE,
    DELETE,
    RESTORE,
}

sealed interface SettingsUiEvent : UiEvent {
    data class UserNameChanged(val value: String) : SettingsUiEvent

    data class EmailChanged(val value: String) : SettingsUiEvent

    data class NotificationsChanged(val enabled: Boolean) : SettingsUiEvent

    data class ThemeChanged(val mode: ThemeMode) : SettingsUiEvent

    data class LanguageChanged(val language: AppLanguage) : SettingsUiEvent

    data class FontSizeChanged(val fontSize: FontSizeOption) : SettingsUiEvent

    data class BackupFileNameChanged(val value: String) : SettingsUiEvent

    data object CreateBackup : SettingsUiEvent

    data object DeleteBackup : SettingsUiEvent

    data object RestoreBackup : SettingsUiEvent

    data object RefreshBackupInfo : SettingsUiEvent

    data class OldPasswordChanged(val value: String) : SettingsUiEvent

    data class NewPasswordChanged(val value: String) : SettingsUiEvent

    data object SavePassword : SettingsUiEvent

    data class StoragePermissionResult(val granted: Boolean) : SettingsUiEvent

    data object LogoutClicked : SettingsUiEvent
}

sealed interface SettingsUiAction : UiAction {
    data class ShowMessage(val message: String) : SettingsUiAction

    data class RequestStoragePermission(val permissions: List<String>) : SettingsUiAction

    data object LoggedOut : SettingsUiAction
}
