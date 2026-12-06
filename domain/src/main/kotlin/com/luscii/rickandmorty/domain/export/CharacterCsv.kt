package com.luscii.rickandmorty.domain.export

import com.luscii.rickandmorty.domain.model.Character
import com.luscii.rickandmorty.domain.model.CharacterStatus

/** Turns characters into CSV text (RFC 4180): a header line, then one line per character. */
object CharacterCsv {
    const val MIME_TYPE = "text/csv"

    private const val HEADER = "id,name,status,species,origin,episode_count,image_url"

    // RFC 4180 ends every line, the last one too, with CRLF.
    private const val LINE_END = "\r\n"

    fun format(characters: List<Character>): String {
        val lines = listOf(HEADER) + characters.map { row(it) }
        return lines.joinToString(LINE_END) + LINE_END
    }

    private fun row(character: Character): String {
        val values = listOf(
            character.id.toString(),
            character.name,
            statusLabel(character.status),
            character.species,
            character.originName,
            character.episodeCount.toString(),
            character.imageUrl,
        )
        return values.joinToString(",") { escape(it) }
    }

    private fun statusLabel(status: CharacterStatus): String = when (status) {
        CharacterStatus.ALIVE -> "Alive"
        CharacterStatus.DEAD -> "Dead"
        CharacterStatus.UNKNOWN -> "Unknown"
    }

    // A value with a comma, a quote or a line break goes inside quotes, and its own quotes are doubled:
    // Rick "the Smart" -> "Rick ""the Smart"""
    private fun escape(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        if (!needsQuotes) return value
        return "\"" + value.replace("\"", "\"\"") + "\""
    }
}
