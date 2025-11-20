package com.rut.mobile.lordoftherings.data.source.remote.characters

import com.rut.mobile.lordoftherings.data.model.CharacterRemoteResponse

interface CharacterRemoteDataSource {
    suspend fun fetchCharacters(
        page: Int,
        limit: Int,
        name: String? = null,
        race: String? = null,
    ): CharacterRemoteResponse
}
