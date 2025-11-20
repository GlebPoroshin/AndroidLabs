package com.rut.mobile.lordoftherings.domain.model

data class CharacterQuery(
    val page: Int,
    val limit: Int,
    val name: String? = null,
    val race: String? = null,
)
