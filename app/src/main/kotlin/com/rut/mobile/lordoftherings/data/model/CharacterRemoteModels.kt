package com.rut.mobile.lordoftherings.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CharacterRemoteResponse(
    @SerialName("docs") val docs: List<CharacterRemoteModel>,
    @SerialName("total") val total: Int,
    @SerialName("limit") val limit: Int,
    @SerialName("page") val page: Int? = null,
    @SerialName("pages") val pages: Int? = null,
    @SerialName("offset") val offset: Int? = null,
)

@Serializable
data class CharacterRemoteModel(
    @SerialName("_id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("race") val race: String? = null,
    @SerialName("gender") val gender: String? = null,
    @SerialName("birth") val birth: String? = null,
    @SerialName("death") val death: String? = null,
    @SerialName("realm") val realm: String? = null,
    @SerialName("spouse") val spouse: String? = null,
    @SerialName("wikiUrl") val wikiUrl: String? = null,
)
