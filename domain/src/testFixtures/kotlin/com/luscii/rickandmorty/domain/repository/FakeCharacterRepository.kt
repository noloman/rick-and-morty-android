package com.luscii.rickandmorty.domain.repository

import com.luscii.rickandmorty.domain.model.Character
import com.luscii.rickandmorty.domain.model.RefreshResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlin.time.Duration.Companion.milliseconds

class FakeCharacterRepository : CharacterRepository {
    private val characters = MutableStateFlow(emptyList<Character>())

    /** The characters a successful refresh can store. */
    var remoteCharacters = emptyList<Character>()

    var refreshResult: RefreshResult = RefreshResult.Success

    override fun observeCharacter(id: Int): Flow<Character?> =
        characters.map { characters -> characters.find { it.id == id } }

    override suspend fun refreshCharacter(id: Int): RefreshResult {
        delay(1.milliseconds) // Suspend like a real request, so tests can see the loading state.
        if (refreshResult == RefreshResult.Success) {
            characters.value = characters.value.filter { it.id != id } + remoteCharacters.filter { it.id == id }
        }
        return refreshResult
    }
}
