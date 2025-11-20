package com.rut.mobile.lordoftherings.data.mapper

import com.rut.mobile.lordoftherings.data.model.CharacterRemoteModel
import com.rut.mobile.lordoftherings.data.model.CharacterRemoteResponse
import com.rut.mobile.lordoftherings.domain.model.Character
import com.rut.mobile.lordoftherings.domain.model.CharacterPage

private fun String?.orNullIfBlank(): String? = this?.takeIf { it.isNotBlank() }

fun CharacterRemoteModel.toDomain() =
    Character(
        id = id,
        name = name,
        race = race.orNullIfBlank(),
        gender = gender.orNullIfBlank(),
        birth = birth.orNullIfBlank(),
        death = death.orNullIfBlank(),
        realm = realm.orNullIfBlank(),
        spouse = spouse.orNullIfBlank(),
        wikiUrl = wikiUrl.orNullIfBlank(),
    )

fun CharacterRemoteResponse.toDomain(): CharacterPage {
    val actualPage =
        when {
            page != null -> page
            offset != null -> (offset / limit) + 1
            else -> 1
        }
    val totalPages =
        when {
            pages != null -> pages
            limit > 0 -> (total + limit - 1) / limit
            else -> 1
        }
    return CharacterPage(
        items = docs.map { it.toDomain() },
        page = actualPage,
        limit = limit,
        totalPages = totalPages,
        total = total,
    )
}
