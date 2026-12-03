package com.luscii.rickandmorty.data.network

import kotlinx.serialization.Serializable

@Serializable
internal data class EpisodePageDto(
    val info: PageInfoDto,
    val results: List<EpisodeDto>,
)

@Serializable
internal data class PageInfoDto(val pages: Int)
