package com.rut.mobile.lordoftherings.auth.domain

sealed class AuthResult {
    data class Success(val name: String?, val email: String) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

interface AuthRepository {
    fun register(name: String, email: String, password: String)

    fun authenticate(email: String, password: String): AuthResult

    fun isAuthorized(): Boolean

    fun setAuthorized(isAuthorized: Boolean)

    fun logout()

    fun currentUserName(): String?

    fun currentUserEmail(): String?
}
