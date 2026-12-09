package me.manulorenzo.rickandmorty.domain.model

import java.time.LocalDate

/**
 * @property airDate null when the air date is unknown.
 */
data class Episode(
    val id: Int,
    val name: String,
    val airDate: LocalDate?,
    val code: String,
    val characterIds: List<Int>,
)
