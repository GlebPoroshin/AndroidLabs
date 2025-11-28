package com.rut.mobile.lordoftherings.domain.usecase

interface GetMaxStoredPageUseCase {
    suspend operator fun invoke(params: Params): Int

    data class Params(
        val name: String? = null,
        val race: String? = null,
    )
}
