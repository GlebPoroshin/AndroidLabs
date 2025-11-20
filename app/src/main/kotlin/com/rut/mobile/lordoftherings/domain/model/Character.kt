package com.rut.mobile.lordoftherings.domain.model

data class Character(
    val id: String,
    val name: String,
    val race: String?,
    val gender: String?,
    val birth: String?,
    val death: String?,
    val realm: String?,
    val spouse: String?,
    val wikiUrl: String?,
)
