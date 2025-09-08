package com.rut.mobile.lordoftherings.signin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignInScreen(
    onBack: () -> Unit = {},
    onSignUp: () -> Unit = {},
    onSignedIn: () -> Unit = {},
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val passwordRequester = remember { FocusRequester() }

    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }

    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    val EMAIL_REGEX = remember {
        "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$".toRegex(RegexOption.IGNORE_CASE)
    }
    fun validate(): Boolean {
        emailError = when {
            email.isBlank() -> "Email is required"
            !EMAIL_REGEX.matches(email) -> "Enter a valid email"
            else -> null
        }
        passwordError = when {
            password.length < 8 -> "Minimum 8 characters"
            else -> null
        }
        return emailError == null && passwordError == null
    }

    val canSubmit by remember(email, password) {
        derivedStateOf { email.isNotBlank() && password.isNotBlank() }
    }

    Scaffold(
        topBar = { AuthTopBar(title = "Sign In", onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .padding(24.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            EmailField(
                email = email,
                error = emailError,
                onChange = {
                    email = it
                    if (emailError != null) emailError = null
                },
                onClear = { email = "" },
                onNext = { passwordRequester.requestFocus() }
            )

            PasswordField(
                password = password,
                showPassword = showPassword,
                error = passwordError,
                onChange = {
                    password = it
                    if (passwordError != null) passwordError = null
                },
                onToggleShow = { showPassword = !showPassword },
                onDone = {
                    focusManager.clearFocus()
                    if (validate()) onSignedIn() else scope.launch {
                        snackbarHostState.showSnackbar("Invalid email or password")
                    }
                },
                modifier = Modifier.focusRequester(passwordRequester)
            )

            PrimaryActionButton(
                text = "Sign In",
                enabled = canSubmit,
                onClick = {
                    focusManager.clearFocus()
                    if (validate()) onSignedIn() else scope.launch {
                        snackbarHostState.showSnackbar("Invalid email or password")
                    }
                }
            )

            TextButton(onClick = onSignUp) { Text("First time? Sign Up!") }
        }
    }
}


