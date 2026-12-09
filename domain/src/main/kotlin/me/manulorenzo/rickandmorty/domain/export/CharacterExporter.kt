package me.manulorenzo.rickandmorty.domain.export

import me.manulorenzo.rickandmorty.domain.model.Character

/** Saves a character's details as a file other apps can open. */
interface CharacterExporter {
    suspend fun export(character: Character): ExportResult
}

sealed interface ExportResult {
    /** [uri] is a content URI other apps can be given to open or share the file, called [fileName]. */
    data class Saved(val uri: String, val fileName: String) : ExportResult

    /** Storage refused the file, for example because the disk is full. */
    data object Failed : ExportResult
}
