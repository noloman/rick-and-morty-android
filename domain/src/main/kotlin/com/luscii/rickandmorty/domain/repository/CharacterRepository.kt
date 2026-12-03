package com.luscii.rickandmorty.domain.repository

import com.luscii.rickandmorty.domain.model.Character
import kotlinx.coroutines.flow.Flow

interface CharacterRepository {
    /** Emits null while the character is not stored locally. */
    fun observeCharacter(id: Int): Flow<Character?>

    /** Returns a failure when the refresh fails. Cancellation is rethrown, never wrapped in the result. */
    suspend fun refreshCharacter(id: Int): Result<Unit>
}
