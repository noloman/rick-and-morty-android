package com.luscii.rickandmorty.domain.repository

import com.luscii.rickandmorty.domain.model.Character
import com.luscii.rickandmorty.domain.model.RefreshResult
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeCharacterRepository : CharacterRepository {
    private val characters = MutableStateFlow(emptyList<Character>())

    /** The characters a successful refresh can store. */
    var remoteCharacters = emptyList<Character>()

    var refreshResult: RefreshResult = RefreshResult.Success

    var refreshCount = 0
        private set

    override fun observeCharacter(id: Int): Flow<Character?> =
        characters.map { characters -> characters.find { it.id == id } }

    override suspend fun refreshCharacter(id: Int): RefreshResult {
        refreshCount++
        delay(1.milliseconds) // Suspend like a real request, so tests can see the loading state.
        if (refreshResult == RefreshResult.Success) {
            characters.value =
                characters.value.filter { it.id != id } + remoteCharacters.filter { it.id == id }
        }
        return refreshResult
    }
}
