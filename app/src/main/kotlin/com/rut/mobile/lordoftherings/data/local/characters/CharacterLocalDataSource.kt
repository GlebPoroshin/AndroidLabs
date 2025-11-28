package com.rut.mobile.lordoftherings.data.local.characters

import com.rut.mobile.lordoftherings.domain.model.Character
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CharacterLocalDataSource(private val dao: CharacterDao) {
    fun observeCharacters(filter: CharacterFilter): Flow<List<Character>> =
        dao.observeCharacters(filter.filterName, filter.raceFilter)
            .map { entities -> entities.map { it.toDomain() } }

    suspend fun maxPage(filter: CharacterFilter): Int = dao.maxPage(filter.filterName, filter.raceFilter)

    suspend fun replacePage(filter: CharacterFilter, page: Int, items: List<Character>) {
        if (page == 1) {
            dao.clearFilter(filter.filterName, filter.raceFilter)
        } else {
            dao.clearPage(filter.filterName, filter.raceFilter, page)
        }
        dao.upsertAll(items.mapIndexed { index, character ->
            character.toEntity(filter, page, index)
        })
    }

    data class CharacterFilter(
        val filterName: String,
        val raceFilter: String,
    )
}

private fun CharacterEntity.toDomain(): Character =
    Character(
        id = id,
        name = name,
        race = race,
        gender = gender,
        birth = birth,
        death = death,
        realm = realm,
        spouse = spouse,
        wikiUrl = wikiUrl,
    )

private fun Character.toEntity(filter: CharacterLocalDataSource.CharacterFilter, page: Int, index: Int): CharacterEntity =
    CharacterEntity(
        id = id,
        name = name,
        race = race,
        gender = gender,
        birth = birth,
        death = death,
        realm = realm,
        spouse = spouse,
        wikiUrl = wikiUrl,
        page = page,
        filterName = filter.filterName,
        raceFilter = filter.raceFilter,
        orderIndex = index,
    )
