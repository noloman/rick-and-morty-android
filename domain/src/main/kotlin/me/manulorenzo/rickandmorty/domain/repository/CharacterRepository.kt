package me.manulorenzo.rickandmorty.domain.repository

import kotlinx.coroutines.flow.Flow
import me.manulorenzo.rickandmorty.domain.model.Character
import me.manulorenzo.rickandmorty.domain.model.RefreshResult

interface CharacterRepository {
    /** Emits null while the character is not stored locally. */
    fun observeCharacter(id: Int): Flow<Character?>

    suspend fun refreshCharacter(id: Int): RefreshResult
}
