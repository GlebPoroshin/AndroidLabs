package com.rut.mobile.lordoftherings.data.repository

import com.rut.mobile.lordoftherings.data.mapper.toDomain
import com.rut.mobile.lordoftherings.data.source.remote.characters.CharacterRemoteDataSource
import com.rut.mobile.lordoftherings.domain.model.CharacterError
import com.rut.mobile.lordoftherings.domain.model.CharacterPage
import com.rut.mobile.lordoftherings.domain.model.CharacterQuery
import com.rut.mobile.lordoftherings.domain.model.CharacterResult
import com.rut.mobile.lordoftherings.domain.repository.CharacterRepository
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import kotlinx.coroutines.CancellationException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class CharacterRepositoryImpl(
    private val remoteDataSource: CharacterRemoteDataSource,
) : CharacterRepository {
    override suspend fun getCharacters(query: CharacterQuery): CharacterResult<CharacterPage> =
        try {
            val response =
                remoteDataSource.fetchCharacters(
                    page = query.page,
                    limit = query.limit,
                    name = query.name,
                    race = query.race,
                )
            if (response.docs.isEmpty() && query.page == 1) {
                CharacterResult.Failure(CharacterError.Empty)
            } else {
                CharacterResult.Success(response.toDomain())
            }
        } catch (throwable: Throwable) {
            CharacterResult.Failure(throwable.toCharacterError())
        }

    private fun Throwable.toCharacterError(): CharacterError =
        when (this) {
            is CancellationException -> throw this
            is UnknownHostException, is IOException, is SocketTimeoutException -> CharacterError.Network
            is ClientRequestException ->
                when (response.status.value) {
                    401 -> CharacterError.Unauthorized
                    404 -> CharacterError.Empty
                    429 -> CharacterError.RateLimited
                    else -> CharacterError.Unexpected(message)
                }
            is ServerResponseException -> CharacterError.Unexpected(message)
            else -> CharacterError.Unexpected(message)
        }
}
