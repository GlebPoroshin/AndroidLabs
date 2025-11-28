package com.rut.mobile.lordoftherings.domain.usecase

import com.rut.mobile.lordoftherings.domain.model.CharacterPage
import com.rut.mobile.lordoftherings.domain.model.CharacterResult

interface RefreshCharactersUseCase {
    suspend operator fun invoke(params: Params): CharacterResult<CharacterPage>

    data class Params(
        val page: Int,
        val limit: Int,
        val name: String? = null,
        val race: String? = null,
    )
}
