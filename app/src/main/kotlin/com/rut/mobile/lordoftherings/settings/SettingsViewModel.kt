package com.rut.mobile.lordoftherings.settings

import androidx.lifecycle.viewModelScope
import com.rut.mobile.lordoftherings.auth.domain.AuthRepository
import com.rut.mobile.lordoftherings.common.mvi.SharedViewModel
import com.rut.mobile.lordoftherings.settings.domain.model.BackupInfo
import com.rut.mobile.lordoftherings.settings.domain.model.BackupSnapshot
import com.rut.mobile.lordoftherings.settings.domain.model.Settings
import com.rut.mobile.lordoftherings.settings.domain.repository.BackupRepository
import com.rut.mobile.lordoftherings.settings.domain.repository.SettingsRepository
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val backupRepository: BackupRepository,
    private val authRepository: AuthRepository,
) : SharedViewModel<SettingsUiState, SettingsUiEvent, SettingsUiAction>(SettingsUiState()) {

    private val storagePermissions = StoragePermissionHelper.requiredPermissions()

    init {
        observeSettings()
    }

    private fun observeSettings() {
        viewModelScope.launch {
            settingsRepository.settingsFlow.collectLatest { settings ->
                updateState {
                    copy(
                        userName = settings.userName,
                        email = settings.email,
                        notificationsEnabled = settings.notificationsEnabled,
                        themeMode = settings.themeMode,
                        appLanguage = settings.appLanguage,
                        fontSize = settings.fontSize,
                        backupFileName = settings.backupFileName,
                    )
                }
                refreshBackupInfo(settings.backupFileName)
            }
        }
    }

    override suspend fun handleEvent(event: SettingsUiEvent) {
        when (event) {
            is SettingsUiEvent.UserNameChanged -> updateUserName(event.value)
            is SettingsUiEvent.EmailChanged -> updateEmail(event.value)
            is SettingsUiEvent.NotificationsChanged -> updateNotifications(event.enabled)
            is SettingsUiEvent.ThemeChanged -> {
                updateState { copy(themeMode = event.mode) }
                settingsRepository.setTheme(event.mode)
            }
            is SettingsUiEvent.LanguageChanged -> {
                updateState { copy(appLanguage = event.language) }
                settingsRepository.setAppLanguage(event.language)
            }
            is SettingsUiEvent.FontSizeChanged -> {
                updateState { copy(fontSize = event.fontSize) }
                settingsRepository.setFontSize(event.fontSize)
            }
            is SettingsUiEvent.BackupFileNameChanged -> updateBackupFileName(event.value)
            SettingsUiEvent.CreateBackup -> ensurePermissionThen(BackupAction.CREATE) { performCreateBackup() }
            SettingsUiEvent.DeleteBackup -> ensurePermissionThen(BackupAction.DELETE) { performDeleteBackup() }
            SettingsUiEvent.RestoreBackup -> ensurePermissionThen(BackupAction.RESTORE) { performRestoreBackup() }
            SettingsUiEvent.RefreshBackupInfo -> refreshBackupInfo()
            is SettingsUiEvent.OldPasswordChanged -> updateState { copy(oldPassword = event.value) }
            is SettingsUiEvent.NewPasswordChanged -> updateState { copy(newPassword = event.value) }
            SettingsUiEvent.SavePassword -> savePassword()
            is SettingsUiEvent.StoragePermissionResult -> handlePermissionResult(event.granted)
            SettingsUiEvent.LogoutClicked -> logout()
        }
    }

    private suspend fun updateUserName(value: String) {
        updateState { copy(userName = value) }
        settingsRepository.setUserName(value)
    }

    private suspend fun updateEmail(value: String) {
        updateState { copy(email = value) }
        settingsRepository.setEmail(value)
    }

    private suspend fun updateNotifications(enabled: Boolean) {
        updateState { copy(notificationsEnabled = enabled) }
        settingsRepository.setNotifications(enabled)
    }

    private suspend fun updateBackupFileName(value: String) {
        updateState { copy(backupFileName = value) }
        settingsRepository.setBackupFileName(value)
        refreshBackupInfo(value)
    }

    private suspend fun performCreateBackup() {
        updateState { copy(isBackupInProgress = true, pendingBackupAction = null) }
        runCatching {
            val snapshot = backupRepository.createBackup(currentState.backupFileName)
            applySnapshot(snapshot)
            sendAction(SettingsUiAction.ShowMessage("Backup created"))
        }.onFailure { throwable ->
            sendAction(SettingsUiAction.ShowMessage(throwable.message ?: "Failed to create backup"))
        }
        updateState { copy(isBackupInProgress = false) }
    }

    private suspend fun performDeleteBackup() {
        updateState { copy(isDeleteInProgress = true, pendingBackupAction = null) }
        runCatching {
            val snapshot = backupRepository.deleteBackup(currentState.backupFileName)
            applySnapshot(snapshot)
            sendAction(SettingsUiAction.ShowMessage("Backup moved to internal storage and deleted externally"))
        }.onFailure { throwable ->
            sendAction(SettingsUiAction.ShowMessage(throwable.message ?: "Failed to delete backup"))
        }
        updateState { copy(isDeleteInProgress = false) }
    }

    private suspend fun performRestoreBackup() {
        updateState { copy(isRestoreInProgress = true, pendingBackupAction = null) }
        runCatching {
            val snapshot = backupRepository.restoreBackup(currentState.backupFileName)
            applySnapshot(snapshot)
            sendAction(SettingsUiAction.ShowMessage("Backup restored to public storage"))
        }.onFailure { throwable ->
            sendAction(SettingsUiAction.ShowMessage(throwable.message ?: "Failed to restore backup"))
        }
        updateState { copy(isRestoreInProgress = false) }
    }

    private suspend fun refreshBackupInfo(fileName: String = currentState.backupFileName) {
        val result = runCatching { backupRepository.snapshot(fileName) }
        result.onSuccess { snapshot -> applySnapshot(snapshot) }
        result.onFailure { throwable ->
            sendAction(SettingsUiAction.ShowMessage(throwable.message ?: "Failed to read backup info"))
        }
    }

    private suspend fun savePassword() {
        val newPassword = currentState.newPassword.trim()
        val oldPassword = currentState.oldPassword
        if (newPassword.isEmpty()) {
            sendAction(SettingsUiAction.ShowMessage("Enter a new password"))
            return
        }

        val stored = settingsRepository.getPassword()
        if (!stored.isNullOrEmpty() && stored != oldPassword) {
            sendAction(SettingsUiAction.ShowMessage("Old password does not match"))
            return
        }

        settingsRepository.updatePassword(newPassword)
        updateState { copy(oldPassword = "", newPassword = "") }
        sendAction(SettingsUiAction.ShowMessage("Password updated"))
    }

    private fun applySnapshot(snapshot: BackupSnapshot) {
        updateState {
            copy(
                backupExternalInfo = snapshot.external.toUi(),
                backupInternalInfo = snapshot.internal.toUi(),
            )
        }
    }

    private fun BackupInfo.toUi(): BackupInfoUi {
        val size = if (exists) formatSize(sizeBytes) else "—"
        val modified = if (exists && lastModified > 0) formatDate(lastModified) else "—"
        return BackupInfoUi(
            exists = exists,
            path = path,
            sizeLabel = size,
            lastModifiedLabel = modified,
            isExternal = isExternal,
        )
    }

    private fun formatSize(size: Long): String {
        if (size <= 0) return "0 B"
        val kilo = 1024.0
        val units = listOf("B", "KB", "MB", "GB")
        var value = size.toDouble()
        var unitIndex = 0
        while (value >= kilo && unitIndex < units.lastIndex) {
            value /= kilo
            unitIndex++
        }
        val formatter = DecimalFormat("#.##")
        return "${formatter.format(value)} ${units[unitIndex]}"
    }

    private fun formatDate(timestamp: Long): String {
        val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        return formatter.format(Date(timestamp))
    }

    private suspend fun ensurePermissionThen(
        action: BackupAction,
        block: suspend () -> Unit,
    ) {
        if (currentState.storagePermissionGranted || storagePermissions.isEmpty()) {
            block()
            return
        }
        updateState { copy(pendingBackupAction = action) }
        sendAction(SettingsUiAction.RequestStoragePermission(storagePermissions))
    }

    private suspend fun handlePermissionResult(granted: Boolean) {
        val pending = currentState.pendingBackupAction
        updateState {
            copy(
                storagePermissionGranted = granted || storagePermissions.isEmpty(),
                pendingBackupAction = if (granted) pending else null,
            )
        }
        if (!granted && pending != null) {
            sendAction(SettingsUiAction.ShowMessage("Storage permission denied"))
            return
        }
        if (granted && pending != null) {
            when (pending) {
                BackupAction.CREATE -> performCreateBackup()
                BackupAction.DELETE -> performDeleteBackup()
                BackupAction.RESTORE -> performRestoreBackup()
            }
        }
    }

    private fun logout() {
        authRepository.logout()
        sendAction(SettingsUiAction.LoggedOut)
    }
}
