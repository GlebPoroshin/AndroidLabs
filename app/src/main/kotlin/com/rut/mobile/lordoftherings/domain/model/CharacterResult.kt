package com.rut.mobile.lordoftherings.domain.model

sealed interface CharacterResult<out T> {
    data class Success<T>(
        val data: T,
    ) : CharacterResult<T>

    data class Failure(
        val error: CharacterError,
    ) : CharacterResult<Nothing>
}

inline fun <T, R> CharacterResult<T>.map(transform: (T) -> R): CharacterResult<R> =
    when (this) {
        is CharacterResult.Success -> CharacterResult.Success(transform(data))
        is CharacterResult.Failure -> this
    }

inline fun <T> CharacterResult<T>.onSuccess(block: (T) -> Unit): CharacterResult<T> =
    apply {
        if (this is CharacterResult.Success) {
            block(data)
        }
    }

inline fun <T> CharacterResult<T>.onFailure(block: (CharacterError) -> Unit): CharacterResult<T> =
    apply {
        if (this is CharacterResult.Failure) {
            block(error)
        }
    }
