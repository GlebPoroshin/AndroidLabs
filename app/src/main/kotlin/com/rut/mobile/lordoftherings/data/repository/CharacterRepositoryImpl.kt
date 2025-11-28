package com.rut.mobile.lordoftherings.data.repository

import com.rut.mobile.lordoftherings.data.local.characters.CharacterLocalDataSource
import com.rut.mobile.lordoftherings.data.mapper.toDomain
import com.rut.mobile.lordoftherings.data.source.remote.characters.CharacterRemoteDataSource
import com.rut.mobile.lordoftherings.domain.model.Character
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
    private val localDataSource: CharacterLocalDataSource,
) : CharacterRepository {

    override fun observeCharacters(query: CharacterQuery): kotlinx.coroutines.flow.Flow<List<Character>> =
        localDataSource.observeCharacters(query.toFilter())

    override suspend fun refreshCharacters(query: CharacterQuery): CharacterResult<CharacterPage> =
        try {
            val response =
                remoteDataSource.fetchCharacters(
                    page = query.page,
                    limit = query.limit,
                    name = query.name,
                    race = query.race,
                )
            val domainPage = response.toDomain()
            if (domainPage.items.isEmpty() && query.page == 1) {
                CharacterResult.Failure(CharacterError.Empty)
            } else {
                localDataSource.replacePage(query.toFilter(), query.page, domainPage.items)
                CharacterResult.Success(domainPage)
            }
        } catch (throwable: Throwable) {
            CharacterResult.Failure(throwable.toCharacterError())
        }

    override suspend fun getCharacters(query: CharacterQuery): CharacterResult<CharacterPage> = refreshCharacters(query)

    override suspend fun maxStoredPage(query: CharacterQuery): Int =
        localDataSource.maxPage(query.toFilter())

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

private fun CharacterQuery.toFilter(): CharacterLocalDataSource.CharacterFilter =
    CharacterLocalDataSource.CharacterFilter(
        filterName = name?.trim()?.lowercase().orEmpty(),
        raceFilter = race?.trim().orEmpty(),
    )
