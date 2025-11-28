package com.rut.mobile.lordoftherings.domain.repository

import com.rut.mobile.lordoftherings.domain.model.Character
import com.rut.mobile.lordoftherings.domain.model.CharacterPage
import com.rut.mobile.lordoftherings.domain.model.CharacterQuery
import com.rut.mobile.lordoftherings.domain.model.CharacterResult
import kotlinx.coroutines.flow.Flow

interface CharacterRepository {
    fun observeCharacters(query: CharacterQuery): Flow<List<Character>>

    suspend fun refreshCharacters(query: CharacterQuery): CharacterResult<CharacterPage>

    suspend fun getCharacters(query: CharacterQuery): CharacterResult<CharacterPage>

    suspend fun maxStoredPage(query: CharacterQuery): Int
}
