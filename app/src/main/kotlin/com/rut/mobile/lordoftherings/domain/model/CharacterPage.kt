package com.rut.mobile.lordoftherings.domain.model

data class CharacterPage(
    val items: List<Character>,
    val page: Int,
    val limit: Int,
    val totalPages: Int,
    val total: Int,
) {
    val isLastPage: Boolean get() = page >= totalPages || items.isEmpty()
}
