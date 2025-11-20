package com.rut.mobile.lordoftherings.home.presentation.model

import com.rut.mobile.lordoftherings.domain.model.Character

fun Character.toUiModel(): CharacterUiModel {
    val subtitleParts = listOfNotNull(race, gender).filter { it.isNotBlank() }
    val subtitle =
        when {
            subtitleParts.isNotEmpty() -> subtitleParts.joinToString(separator = " • ")
            else -> race?.takeIf { it.isNotBlank() }?.trim() ?: "Unknown"
        }
    val lifeSpan =
        listOfNotNull(
            birth?.takeIf { it.isNotBlank() },
            death?.takeIf { it.isNotBlank() },
        ).joinToString(separator = " — ").takeIf { it.isNotBlank() }

    val supporting = lifeSpan ?: realm?.takeIf { it.isNotBlank() } ?: spouse?.takeIf { it.isNotBlank() }

    return CharacterUiModel(
        id = id,
        name = name,
        race = race?.takeIf { it.isNotBlank() }?.trim(),
        subtitle = subtitle,
        supporting = supporting,
    )
}
