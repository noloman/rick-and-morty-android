package com.luscii.rickandmorty.data.network

import com.luscii.rickandmorty.domain.model.Character
import com.luscii.rickandmorty.domain.model.CharacterStatus
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class CharacterDto(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String,
    @SerialName("status") val status: String,
    @SerialName("species") val species: String,
    @SerialName("origin") val origin: OriginDto,
    @SerialName("image") val imageUrl: String,
    @SerialName("episode") val episodeUrls: List<String>,
)

@Serializable
internal data class OriginDto(@SerialName("name") val name: String)

internal fun CharacterDto.toDomain() = Character(
    id = id,
    name = name,
    status = parseStatus(status),
    species = species,
    originName = origin.name,
    imageUrl = imageUrl,
    episodeCount = episodeUrls.size,
)

private fun parseStatus(text: String): CharacterStatus =
    when (text.lowercase()) {
        "alive" -> CharacterStatus.ALIVE
        "dead" -> CharacterStatus.DEAD
        else -> CharacterStatus.UNKNOWN
    }
