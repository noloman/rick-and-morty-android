package me.manulorenzo.rickandmorty.data.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class EpisodePageDto(
    @SerialName("info") val info: PageInfoDto,
    @SerialName("results") val results: List<EpisodeDto>,
)

@Serializable
internal data class PageInfoDto(@SerialName("pages") val pages: Int)
