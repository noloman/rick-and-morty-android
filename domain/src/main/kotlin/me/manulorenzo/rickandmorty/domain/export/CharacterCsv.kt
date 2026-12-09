package me.manulorenzo.rickandmorty.domain.export

import me.manulorenzo.rickandmorty.domain.model.Character
import me.manulorenzo.rickandmorty.domain.model.CharacterStatus

/**
 * Turns characters into CSV text (RFC 4180): a header line, then one line per character, with the details the character
 * screen shows: name, status, species, origin and episode count.
 */
object CharacterCsv {
    const val MIME_TYPE = "text/csv"

    private const val HEADER = "name,status,species,origin,episode_count"

    // RFC 4180 ends every line, the last one too, with CRLF.
    private const val LINE_END = "\r\n"

    // Well under the 255 bytes most file systems allow, even when every letter takes several bytes.
    private const val MAX_NAME_LENGTH = 100

    /**
     * "Rick Sanchez" -> "Rick Sanchez.csv". Replaces only the characters a file name can't hold, so "Rick/Morty" can't
     * make a folder, and falls back to "character-1.csv" when no letter or digit is left.
     */
    fun fileName(character: Character): String {
        val safeName = character.name.trim()
            // The characters Android's FAT rule (FileUtils.isValidFatFilenameChar) rejects.
            .map { if (it.isISOControl() || it in "\"*/:<>?\\|") '_' else it }
            .joinToString("")
            .take(MAX_NAME_LENGTH)
            .trimEnd()
        val hasLetterOrDigit = safeName.any { it.isLetterOrDigit() }
        val name = if (hasLetterOrDigit) safeName else "character-${character.id}"
        return "$name.csv"
    }

    fun format(characters: List<Character>): String {
        val lines = listOf(HEADER) + characters.map { row(it) }
        return lines.joinToString(LINE_END) + LINE_END
    }

    private fun row(character: Character): String {
        val values = listOf(
            character.name,
            statusLabel(character.status),
            character.species,
            character.originName,
            character.episodeCount.toString(),
        )
        return values.joinToString(",") { escape(it) }
    }

    private fun statusLabel(status: CharacterStatus): String = when (status) {
        CharacterStatus.ALIVE -> "Alive"
        CharacterStatus.DEAD -> "Dead"
        CharacterStatus.UNKNOWN -> "Unknown"
    }

    // A spreadsheet runs a cell that starts with one of these as a formula, so such a value gets a leading
    // apostrophe and opens as plain text (OWASP's advice against CSV injection): =1+1 -> '=1+1
    private const val FORMULA_START = "=+-@\t\r"

    // A value with a comma, a quote or a line break goes inside quotes, and its own quotes are doubled:
    // Rick "the Smart" -> "Rick ""the Smart"""
    private fun escape(text: String): String {
        val value = if (text.isNotEmpty() && text[0] in FORMULA_START) "'$text" else text
        val needsQuotes = value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        if (!needsQuotes) return value
        return "\"" + value.replace("\"", "\"\"") + "\""
    }
}
