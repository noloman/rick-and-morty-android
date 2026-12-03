package com.luscii.rickandmorty.domain.model

import java.time.LocalDate

/**
 * @property airDate null when the API sends a date we cannot parse; show [rawAirDate] instead.
 */
data class Episode(
    val id: Int,
    val name: String,
    val airDate: LocalDate?,
    val rawAirDate: String,
    val code: String,
    val characterIds: List<Int>,
)
