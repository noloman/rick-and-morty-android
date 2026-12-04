package com.luscii.rickandmorty.episodes

import com.luscii.rickandmorty.domain.model.Episode
import java.time.format.DateTimeFormatter

private val airDateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy")

data class EpisodeItem(
    val id: Int,
    val name: String,
    val airDate: String?,
    val code: String,
)

internal fun Episode.toItem() = EpisodeItem(
    id = id,
    name = name,
    airDate = airDate?.format(airDateFormat),
    code = code,
)
