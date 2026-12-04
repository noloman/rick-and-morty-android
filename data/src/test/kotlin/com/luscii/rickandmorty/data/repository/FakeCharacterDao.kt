package com.luscii.rickandmorty.data.repository

import com.luscii.rickandmorty.data.database.CharacterDao
import com.luscii.rickandmorty.data.database.CharacterEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal class FakeCharacterDao : CharacterDao {
    private val characters = MutableStateFlow(emptyMap<Int, CharacterEntity>())

    override fun observe(id: Int): Flow<CharacterEntity?> = characters.map { it[id] }

    override suspend fun upsert(character: CharacterEntity) {
        characters.value += character.id to character
    }
}
