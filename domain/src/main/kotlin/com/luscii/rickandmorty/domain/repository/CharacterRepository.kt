package com.luscii.rickandmorty.domain.repository

import com.luscii.rickandmorty.domain.model.Character
import com.luscii.rickandmorty.domain.model.RefreshResult
import kotlinx.coroutines.flow.Flow

interface CharacterRepository {
    /** Emits null while the character is not stored locally. */
    fun observeCharacter(id: Int): Flow<Character?>

    suspend fun refreshCharacter(id: Int): RefreshResult
}
