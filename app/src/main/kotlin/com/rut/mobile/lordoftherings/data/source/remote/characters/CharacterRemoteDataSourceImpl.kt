package com.rut.mobile.lordoftherings.data.source.remote.characters

import com.rut.mobile.lordoftherings.data.model.CharacterRemoteResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class CharacterRemoteDataSourceImpl(
    private val client: HttpClient,
) : CharacterRemoteDataSource {
    override suspend fun fetchCharacters(
        page: Int,
        limit: Int,
        name: String?,
        race: String?,
    ): CharacterRemoteResponse =
        client
            .get("character") {
                parameter("page", page)
                parameter("limit", limit)
                if (!name.isNullOrBlank()) {
                    parameter("name", name)
                }
                if (!race.isNullOrBlank()) {
                    parameter("race", race)
                }
            }.body()
}
