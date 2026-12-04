package com.luscii.rickandmorty.data.repository

import com.luscii.rickandmorty.data.network.RickAndMortyApi
import com.luscii.rickandmorty.data.network.toDomain
import com.luscii.rickandmorty.domain.model.Character
import com.luscii.rickandmorty.domain.model.RefreshResult
import com.luscii.rickandmorty.domain.repository.CharacterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

internal class CharacterRepositoryImpl(private val api: RickAndMortyApi) : CharacterRepository {
    // TODO: store the characters in Room, so they are still there after a restart.
    private val characters = MutableStateFlow(emptyMap<Int, Character>())

    override fun observeCharacter(id: Int): Flow<Character?> = characters.map { it[id] }

    override suspend fun refreshCharacter(id: Int): RefreshResult = fetchAndSave(
        fetch = { api.getCharacter(id).toDomain() },
        save = { character -> characters.update { it + (id to character) } },
    )
}
