package com.rut.mobile.lordoftherings.data.local.characters

import androidx.room.Entity

@Entity(
    tableName = "characters",
    primaryKeys = ["id", "filterName", "raceFilter"],
)
data class CharacterEntity(
    val id: String,
    val name: String,
    val race: String?,
    val gender: String?,
    val birth: String?,
    val death: String?,
    val realm: String?,
    val spouse: String?,
    val wikiUrl: String?,
    val page: Int,
    val filterName: String,
    val raceFilter: String,
    val orderIndex: Int,
)
