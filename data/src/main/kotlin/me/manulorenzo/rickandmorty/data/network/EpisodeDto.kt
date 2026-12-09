package me.manulorenzo.rickandmorty.data.network

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale
import java.util.logging.Level
import java.util.logging.Logger
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import me.manulorenzo.rickandmorty.data.database.EpisodeEntity

@Serializable
internal data class EpisodeDto(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String,
    @SerialName("air_date") val airDate: String? = null,
    @SerialName("episode") val code: String,
    @SerialName("characters") val characterUrls: List<String>,
)

internal fun EpisodeDto.toEntity() = EpisodeEntity(
    id = id,
    name = name,
    airDate = airDate?.let(::parseAirDate),
    code = code,
    characterIds = characterUrls.mapNotNull(::parseCharacterId),
)

private val logger = Logger.getLogger("EpisodeDto")

private val airDateFormat = DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.US)

private fun parseAirDate(text: String): LocalDate? = try {
    LocalDate.parse(text, airDateFormat)
} catch (e: DateTimeParseException) {
    logger.log(Level.WARNING, "Unexpected air date: $text", e)
    null
}

private fun parseCharacterId(url: String): Int? {
    val id = url.substringAfterLast('/').toIntOrNull()
    if (id == null) logger.warning("Unexpected character URL: $url")
    return id
}
