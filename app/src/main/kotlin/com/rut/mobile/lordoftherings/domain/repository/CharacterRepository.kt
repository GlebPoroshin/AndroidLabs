package com.rut.mobile.lordoftherings.domain.repository

import com.rut.mobile.lordoftherings.domain.model.CharacterPage
import com.rut.mobile.lordoftherings.domain.model.CharacterQuery
import com.rut.mobile.lordoftherings.domain.model.CharacterResult

interface CharacterRepository {
    suspend fun getCharacters(query: CharacterQuery): CharacterResult<CharacterPage>
}
