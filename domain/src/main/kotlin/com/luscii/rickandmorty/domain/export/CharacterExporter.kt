package com.luscii.rickandmorty.domain.export

import com.luscii.rickandmorty.domain.model.Character

/** Saves a character's details as a file other apps can open. */
interface CharacterExporter {
    suspend fun export(character: Character): ExportResult
}

sealed interface ExportResult {
    /** [uri] is a content URI other apps can be given to open or share the file. */
    data class Saved(val uri: String) : ExportResult

    /** Storage refused the file, for example because the disk is full. */
    data object Failed : ExportResult
}
