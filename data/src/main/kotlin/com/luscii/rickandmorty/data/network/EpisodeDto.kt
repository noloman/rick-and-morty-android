package com.luscii.rickandmorty.data.network

import android.util.Log
import com.luscii.rickandmorty.domain.model.Episode
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

@Serializable
internal data class EpisodeDto(
    val id: Int,
    val name: String,
    @SerialName("air_date") val airDate: String,
    @SerialName("episode") val code: String,
    @SerialName("characters") val characterUrls: List<String>,
)

internal fun EpisodeDto.toDomain() = Episode(
    id = id,
    name = name,
    airDate = parseAirDate(airDate),
    code = code,
    characterIds = characterUrls.mapNotNull(::parseCharacterId),
)

private const val TAG = "EpisodeDto"

private val airDateFormat = DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.US)

private fun parseAirDate(text: String): LocalDate? =
    try {
        LocalDate.parse(text, airDateFormat)
    } catch (e: DateTimeParseException) {
        Log.w(TAG, "Unexpected air date: $text", e)
        null
    }

private fun parseCharacterId(url: String): Int? {
    val id = url.substringAfterLast('/').toIntOrNull()
    if (id == null) Log.w(TAG, "Unexpected character URL: $url")
    return id
}
