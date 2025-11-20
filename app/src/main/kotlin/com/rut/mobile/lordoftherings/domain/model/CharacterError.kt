package com.rut.mobile.lordoftherings.domain.model

sealed interface CharacterError {
    data object Network : CharacterError

    data object Unauthorized : CharacterError

    data object RateLimited : CharacterError

    data object Empty : CharacterError

    data class Unexpected(
        val message: String? = null,
    ) : CharacterError
}
