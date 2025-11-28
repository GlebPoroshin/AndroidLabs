package com.rut.mobile.lordoftherings.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.rut.mobile.lordoftherings.settings.domain.model.AppLanguage
import com.rut.mobile.lordoftherings.settings.domain.model.FontSizeOption
import com.rut.mobile.lordoftherings.settings.domain.model.ThemeMode
import com.rut.mobile.lordoftherings.settings.domain.model.resolveDarkTheme
import com.rut.mobile.lordoftherings.settings.domain.model.scaleFactor
import com.rut.mobile.lordoftherings.ui.theme.LordOfTheRingsTheme
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit = {},
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.viewState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions(),
            onResult = { result ->
                val granted = result.values.all { it }
                viewModel.onEvent(SettingsUiEvent.StoragePermissionResult(granted))
            },
        )

    LaunchedEffect(viewModel) {
        viewModel.viewAction.collect { action ->
            when (action) {
                is SettingsUiAction.ShowMessage -> snackbarHostState.showSnackbar(action.message)
                is SettingsUiAction.RequestStoragePermission -> {
                    if (action.permissions.isEmpty()) {
                        viewModel.onEvent(SettingsUiEvent.StoragePermissionResult(true))
                    } else {
                        permissionLauncher.launch(action.permissions.toTypedArray())
                    }
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        val hasPermissions = StoragePermissionHelper.hasPermissions(context)
        viewModel.onEvent(SettingsUiEvent.StoragePermissionResult(hasPermissions))
    }

    val darkTheme = state.themeMode.resolveDarkTheme(androidx.compose.foundation.isSystemInDarkTheme())
    val fontScale = state.fontSize.scaleFactor()

    LordOfTheRingsTheme(darkTheme = darkTheme, fontScale = fontScale) {
        val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                TopAppBar(
                    title = { Text(text = "Settings") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    scrollBehavior = scrollBehavior,
                )
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        ) { innerPadding ->
            Column(
                modifier =
                    Modifier
                        .padding(innerPadding)
                        .padding(16.dp)
                        .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SectionHeader(title = "Profile")
                OutlinedTextField(
                    value = state.userName,
                    onValueChange = { viewModel.onEvent(SettingsUiEvent.UserNameChanged(it)) },
                    label = { Text("Nickname / Email") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = state.email,
                    onValueChange = { viewModel.onEvent(SettingsUiEvent.EmailChanged(it)) },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                )

                SectionHeader(title = "Password")
                PasswordFields(
                    oldPassword = state.oldPassword,
                    newPassword = state.newPassword,
                    onOldChanged = { viewModel.onEvent(SettingsUiEvent.OldPasswordChanged(it)) },
                    onNewChanged = { viewModel.onEvent(SettingsUiEvent.NewPasswordChanged(it)) },
                    onSave = { viewModel.onEvent(SettingsUiEvent.SavePassword) },
                    isBusy = state.isBusy,
                )

                SectionHeader(title = "Preferences")
                SettingRow(label = "Notifications") {
                    Switch(
                        checked = state.notificationsEnabled,
                        onCheckedChange = { viewModel.onEvent(SettingsUiEvent.NotificationsChanged(it)) },
                    )
                }

                DropdownSetting(
                    label = "Theme",
                    value = state.themeMode,
                    options = ThemeMode.values().toList(),
                    onSelect = { viewModel.onEvent(SettingsUiEvent.ThemeChanged(it)) },
                )

                DropdownSetting(
                    label = "Language",
                    value = state.appLanguage,
                    options = AppLanguage.values().toList(),
                    onSelect = { viewModel.onEvent(SettingsUiEvent.LanguageChanged(it)) },
                )

                Text(text = "Font size", style = androidx.compose.material3.MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FontSizeOption.values().forEach { option ->
                        AssistChip(
                            onClick = { viewModel.onEvent(SettingsUiEvent.FontSizeChanged(option)) },
                            label = { Text(option.name.lowercase().replaceFirstChar { it.uppercase() }) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor =
                                    if (state.fontSize == option) androidx.compose.material3.MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                    else androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant,
                            ),
                        )
                    }
                }

                SectionHeader(title = "Backup")
                OutlinedTextField(
                    value = state.backupFileName,
                    onValueChange = { viewModel.onEvent(SettingsUiEvent.BackupFileNameChanged(it)) },
                    label = { Text("Backup file name") },
                    modifier = Modifier.fillMaxWidth(),
                )

                BackupActions(
                    state = state,
                    onCreate = { viewModel.onEvent(SettingsUiEvent.CreateBackup) },
                    onDelete = { viewModel.onEvent(SettingsUiEvent.DeleteBackup) },
                    onRestore = { viewModel.onEvent(SettingsUiEvent.RestoreBackup) },
                )

                BackupInfoCard(title = "External backup", info = state.backupExternalInfo)
                BackupInfoCard(title = "Internal copy", info = state.backupInternalInfo)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun SettingRow(
    label: String,
    trailing: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label)
        trailing()
    }
}

@Composable
private fun <T> DropdownSetting(
    label: String,
    value: T,
    options: List<T>,
    onSelect: (T) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val text = value.toString().lowercase().replaceFirstChar { it.uppercase() }
    Box {
        OutlinedTextField(
            value = text,
            onValueChange = {},
            label = { Text(label) },
            readOnly = true,
            trailingIcon = { Icon(imageVector = Icons.Filled.ArrowDropDown, contentDescription = null) },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth(),
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.toString().lowercase().replaceFirstChar { it.uppercase() }) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun PasswordFields(
    oldPassword: String,
    newPassword: String,
    onOldChanged: (String) -> Unit,
    onNewChanged: (String) -> Unit,
    onSave: () -> Unit,
    isBusy: Boolean,
) {
    var showOld by remember { mutableStateOf(false) }
    var showNew by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = oldPassword,
        onValueChange = onOldChanged,
        label = { Text("Old password") },
        modifier = Modifier.fillMaxWidth(),
        visualTransformation = if (showOld) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            TextButton(onClick = { showOld = !showOld }) {
                Text(if (showOld) "Hide" else "Show")
            }
        },
        keyboardOptions = KeyboardOptions(autoCorrect = false),
    )
    OutlinedTextField(
        value = newPassword,
        onValueChange = onNewChanged,
        label = { Text("New password") },
        modifier = Modifier.fillMaxWidth(),
        visualTransformation = if (showNew) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            TextButton(onClick = { showNew = !showNew }) {
                Text(if (showNew) "Hide" else "Show")
            }
        },
        keyboardOptions = KeyboardOptions(autoCorrect = false),
    )
    Button(
        onClick = onSave,
        enabled = newPassword.isNotBlank() && !isBusy,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text("Save password")
    }
}

@Composable
private fun BackupActions(
    state: SettingsUiState,
    onCreate: () -> Unit,
    onDelete: () -> Unit,
    onRestore: () -> Unit,
) {
    val isBusy = state.isBusy
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = onCreate,
            enabled = !isBusy,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (state.isBackupInProgress) {
                CircularProgressIndicator(modifier = Modifier.height(18.dp), strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
            } else {
                Icon(imageVector = Icons.Filled.Backup, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text("Create backup")
        }

        Button(
            onClick = onDelete,
            enabled = state.backupExternalInfo.exists && !isBusy,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (state.isDeleteInProgress) {
                CircularProgressIndicator(modifier = Modifier.height(18.dp), strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
            } else {
                Icon(imageVector = Icons.Filled.Delete, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text("Delete external & keep copy")
        }

        Button(
            onClick = onRestore,
            enabled = state.backupInternalInfo.exists && !isBusy,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (state.isRestoreInProgress) {
                CircularProgressIndicator(modifier = Modifier.height(18.dp), strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
            } else {
                Icon(imageVector = Icons.Filled.Restore, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text("Restore from internal copy")
        }
    }
}

@Composable
private fun BackupInfoCard(
    title: String,
    info: BackupInfoUi,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = title, style = androidx.compose.material3.MaterialTheme.typography.titleSmall)
            Text(
                text = if (info.exists) "Status: available" else "Status: missing",
                color = if (info.exists) androidx.compose.material3.MaterialTheme.colorScheme.primary else androidx.compose.material3.MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Medium,
            )
            Text(text = "Path: ${info.path ?: "—"}", maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(text = "Size: ${info.sizeLabel}")
            Text(text = "Last modified: ${info.lastModifiedLabel}")
        }
    }
}
