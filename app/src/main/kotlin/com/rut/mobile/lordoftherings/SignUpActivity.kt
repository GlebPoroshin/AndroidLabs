package com.rut.mobile.lordoftherings

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rut.mobile.lordoftherings.ui.theme.LordOfTheRingsTheme
import kotlinx.coroutines.launch

class SignUpActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LordOfTheRingsTheme {
                SignUpScreen(
                    onBackToSignIn = {
                        startActivity(Intent(this, SignInActivity::class.java))
                        finish()
                    },
                    onRegistered = {
                        startActivity(Intent(this, HomeActivity::class.java))
                        finish()
                    },
                    onNavigateBack = {
                        finish()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SignUpScreen(
    onBackToSignIn: () -> Unit = {},
    onRegistered: () -> Unit = {},
    onNavigateBack: () -> Unit = {},
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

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
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Sign Up",
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = null
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .padding(24.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; if (nameError != null) nameError = null },
                label = { Text("Name/Username") },
                isError = nameError != null,
                supportingText = { nameError?.let { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { emailRequester.requestFocus() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(nameRequester)
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it; if (emailError != null) emailError = null },
                label = { Text("Email") },
                isError = emailError != null,
                supportingText = { emailError?.let { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(onNext = { passRequester.requestFocus() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(emailRequester)
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it; if (passwordError != null) passwordError = null },
                label = { Text("Password") },
                isError = passwordError != null,
                supportingText = { passwordError?.let { Text(it) } },
                singleLine = true,
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    val icon = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(icon, contentDescription = if (showPassword) "Hide password" else "Show password")
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { confirmRequester.requestFocus() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(passRequester)
            )
            OutlinedTextField(
                value = confirm,
                onValueChange = { confirm = it; if (confirmError != null) confirmError = null },
                label = { Text("Confirm Password") },
                isError = confirmError != null,
                supportingText = { confirmError?.let { Text(it) } },
                singleLine = true,
                visualTransformation = if (showConfirm) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    val icon = if (showConfirm) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility
                    IconButton(onClick = { showConfirm = !showConfirm }) {
                        Icon(icon, contentDescription = if (showConfirm) "Hide password" else "Show password")
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.clearFocus() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(confirmRequester)
            )

            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                OutlinedTextField(
                    readOnly = true,
                    value = race,
                    onValueChange = {},
                    label = { Text("Race") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    listOf("Human", "Elf", "Dwarf", "Hobbit", "Maiar").forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                race = option
                                expanded = false
                            }
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(value = agreed, role = Role.Checkbox) { agreed = it }
                    .padding(top = 4.dp)
            ) {
                Checkbox(checked = agreed, onCheckedChange = null)
                Text(text = "I agree to the rules", modifier = Modifier.padding(start = 8.dp))
            }

            Button(
                onClick = {
                    focusManager.clearFocus()
                    if (validate()) {
                        scope.launch { snackbarHostState.showSnackbar("Account created") }
                        onRegistered()
                    }
                },
                enabled = canRegister,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Register") }

            TextButton(onClick = onBackToSignIn) { Text("Already have an account? Sign In") }
        }
    }
}

@Preview
@Composable
private fun SignUpScreenPreview() {
    LordOfTheRingsTheme {
        Surface {
            SignUpScreen()
        }
    }
}
