package com.rut.mobile.lordoftherings.auth.data

import android.content.SharedPreferences
import com.rut.mobile.lordoftherings.auth.domain.AuthRepository
import com.rut.mobile.lordoftherings.auth.domain.AuthResult

class AuthRepositoryImpl(private val prefs: SharedPreferences) : AuthRepository {
    private val keyEmail = "auth_email"
    private val keyPassword = "auth_password"
    private val keyName = "auth_name"
    private val keyAuthorized = "auth_authorized"

    override fun register(name: String, email: String, password: String) {
        prefs.edit()
            .putString(keyName, name)
            .putString(keyEmail, email)
            .putString(keyPassword, password)
            .apply()
    }

    override fun authenticate(email: String, password: String): AuthResult {
        val storedEmail = prefs.getString(keyEmail, null)
        val storedPassword = prefs.getString(keyPassword, null)
        val storedName = prefs.getString(keyName, null)

        return when {
            storedEmail.isNullOrEmpty() || storedPassword.isNullOrEmpty() ->
                AuthResult.Error("Account not found. Please sign up")
            storedEmail.equals(email, ignoreCase = true) && storedPassword == password -> {
                setAuthorized(true)
                AuthResult.Success(name = storedName, email = storedEmail)
            }
            storedEmail.equals(email, ignoreCase = true) -> AuthResult.Error("Incorrect password")
            else -> AuthResult.Error("Account not found for this email")
        }
    }

    override fun isAuthorized(): Boolean = prefs.getBoolean(keyAuthorized, false)

    override fun setAuthorized(isAuthorized: Boolean) {
        prefs.edit().putBoolean(keyAuthorized, isAuthorized).apply()
    }

    override fun logout() {
        prefs.edit().putBoolean(keyAuthorized, false).apply()
    }

    override fun currentUserName(): String? = prefs.getString(keyName, null)

    override fun currentUserEmail(): String? = prefs.getString(keyEmail, null)
}
