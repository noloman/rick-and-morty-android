package me.manulorenzo.rickandmorty.domain.export

import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import me.manulorenzo.rickandmorty.domain.model.Character

class FakeCharacterExporter : CharacterExporter {
    var result: ExportResult = ExportResult.Saved("content://exports/1", "Rick Sanchez.csv")

    val exported = mutableListOf<Character>()

    override suspend fun export(character: Character): ExportResult {
        exported += character
        delay(1.milliseconds) // Suspend like real file writing.
        return result
    }
}
