package me.manulorenzo.rickandmorty.data.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import me.manulorenzo.rickandmorty.data.database.CharacterEntity

/**
 * The API says "unknown" when it doesn't know a value, so a null or missing detail gets the
 * same word instead of failing the whole response.
 */
@Serializable
internal data class CharacterDto(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String,
    @SerialName("status") val status: String = UNKNOWN,
    @SerialName("species") val species: String = UNKNOWN,
    @SerialName("origin") val origin: OriginDto = OriginDto(UNKNOWN),
    @SerialName("image") val imageUrl: String = "",
    @SerialName("episode") val episodeUrls: List<String>,
)

@Serializable
internal data class OriginDto(@SerialName("name") val name: String = UNKNOWN)

private const val UNKNOWN = "unknown"

internal fun CharacterDto.toEntity() = CharacterEntity(
    id = id,
    name = name,
    status = status,
    species = species,
    originName = origin.name,
    imageUrl = imageUrl,
    episodeCount = episodeUrls.size,
)
