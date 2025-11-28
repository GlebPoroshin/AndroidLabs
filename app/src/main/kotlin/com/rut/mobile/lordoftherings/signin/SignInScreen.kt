package com.rut.mobile.lordoftherings.signin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.rut.mobile.lordoftherings.auth.domain.AuthResult
import kotlinx.coroutines.launch

private fun handleSignIn(
    email: String,
    password: String,
    validateInputs: () -> Boolean,
    validator: (String, String) -> AuthResult,
    onSignedIn: () -> Unit,
    scope: kotlinx.coroutines.CoroutineScope,
    snackbarHostState: SnackbarHostState,
) {
    if (!validateInputs()) {
        scope.launch { snackbarHostState.showSnackbar("Invalid email or password") }
        return
    }
    when (val result = validator(email, password)) {
        is AuthResult.Success -> onSignedIn()
        is AuthResult.Error -> scope.launch { snackbarHostState.showSnackbar(result.message) }
    }
}

@Composable
fun SignInScreen(
    onBack: () -> Unit = {},
    onSignUp: () -> Unit = {},
    onSignedIn: () -> Unit = {},
    onValidateCredentials: (email: String, password: String) -> AuthResult,
    userName: String? = null,
    userEmail: String? = null,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val passwordRequester = remember { FocusRequester() }

    var email by rememberSaveable(userEmail) { mutableStateOf(userEmail ?: "") }
    var password by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }

    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    val emailRegex =
        remember {
            "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$".toRegex(RegexOption.IGNORE_CASE)
        }

    fun validate(): Boolean {
        emailError =
            when {
                email.isBlank() -> "Email is required"
                !emailRegex.matches(email) -> "Enter a valid email"
                else -> null
            }
        passwordError =
            when {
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
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { inner ->
        Column(
            modifier =
                Modifier
                    .padding(inner)
                    .padding(24.dp)
                    .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (userName != null || userEmail != null) {
                Text(text = "Welcome, ${userName ?: ""}")
            }
            EmailField(
                email = email,
                error = emailError,
                onChange = {
                    email = it
                    if (emailError != null) emailError = null
                },
                onClear = { email = "" },
                onNext = { passwordRequester.requestFocus() },
                modifier = Modifier.fillMaxWidth(),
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
                    handleSignIn(
                        email,
                        password,
                        ::validate,
                        onValidateCredentials,
                        onSignedIn,
                        scope,
                        snackbarHostState,
                    )
                },
                modifier =
                    Modifier
                        .focusRequester(passwordRequester)
                        .fillMaxWidth(),
            )

            PrimaryActionButton(
                text = "Sign In",
                enabled = canSubmit,
                onClick = {
                    focusManager.clearFocus()
                    handleSignIn(
                        email,
                        password,
                        ::validate,
                        onValidateCredentials,
                        onSignedIn,
                        scope,
                        snackbarHostState,
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            )

            TextButton(onClick = onSignUp) { Text("First time? Sign Up!") }
        }
    }
}
