package com.rut.mobile.lordoftherings.signup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(
    onBackToSignIn: () -> Unit = {},
    onRegistered: () -> Unit = {},
    onNavigateBack: () -> Unit = {},
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current

    val nameRequester = remember { FocusRequester() }
    val emailRequester = remember { FocusRequester() }
    val passRequester = remember { FocusRequester() }
    val confirmRequester = remember { FocusRequester() }

    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var race by rememberSaveable { mutableStateOf("Human") }
    var expanded by remember { mutableStateOf(false) }
    var agreed by rememberSaveable { mutableStateOf(false) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmError by remember { mutableStateOf<String?>(null) }

    var showPassword by rememberSaveable { mutableStateOf(false) }
    var showConfirm by rememberSaveable { mutableStateOf(false) }

    val EMAIL_REGEX = remember {
        "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$".toRegex(RegexOption.IGNORE_CASE)
    }
    fun validate(): Boolean {
        nameError = if (name.isBlank()) "Please enter your name" else null
        emailError = when {
            email.isBlank() -> "Email is required"
            !EMAIL_REGEX.matches(email) -> "Enter a valid email"
            else -> null
        }
        passwordError = when {
            password.length < 8 -> "Minimum 8 characters"
            password.firstOrNull { it.isDigit() } == null -> "Add at least 1 digit"
            else -> null
        }
        confirmError = when {
            confirm.isBlank() -> "Confirm your password"
            confirm != password -> "Passwords do not match"
            else -> null
        }
        return listOf(nameError, emailError, passwordError, confirmError).all { it == null } && agreed
    }

    val canRegister by remember(name, email, password, confirm, agreed) {
        derivedStateOf {
            name.isNotBlank()
            && email.isNotBlank()
            && password.isNotBlank()
            && confirm.isNotBlank()
            && agreed
        }
    }

    Scaffold(
        topBar = { SignUpTopBar(onBack = onNavigateBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .padding(24.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            NameField(
                name = name,
                error = nameError,
                onChange = { name = it; if (nameError != null) nameError = null },
                modifier = Modifier.focusRequester(nameRequester),
                onNext = { emailRequester.requestFocus() }
            )
            EmailField(
                email = email,
                error = emailError,
                onChange = { email = it; if (emailError != null) emailError = null },
                modifier = Modifier.focusRequester(emailRequester),
                onNext = { passRequester.requestFocus() }
            )
            PasswordField(
                label = "Password",
                value = password,
                show = showPassword,
                error = passwordError,
                onChange = { password = it; if (passwordError != null) passwordError = null },
                onToggleShow = { showPassword = !showPassword },
                modifier = Modifier.focusRequester(passRequester),
                onNext = { confirmRequester.requestFocus() }
            )
            PasswordField(
                label = "Confirm Password",
                value = confirm,
                show = showConfirm,
                error = confirmError,
                onChange = { confirm = it; if (confirmError != null) confirmError = null },
                onToggleShow = { showConfirm = !showConfirm },
                modifier = Modifier.focusRequester(confirmRequester),
                onNext = { focusManager.clearFocus() }
            )

            RaceDropdown(
                race = race,
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                onSelect = { option ->
                    race = option
                    expanded = false
                }
            )

            AgreementRow(agreed = agreed, onToggle = { agreed = it })

            PrimaryActionButton(
                text = "Register",
                enabled = canRegister,
                onClick = {
                    focusManager.clearFocus()
                    if (validate()) {
                        scope.launch { snackbarHostState.showSnackbar("Account created") }
                        onRegistered()
                    }
                }
            )

            TextButton(onClick = onBackToSignIn) { Text("Already have an account? Sign In") }
        }
    }
}


