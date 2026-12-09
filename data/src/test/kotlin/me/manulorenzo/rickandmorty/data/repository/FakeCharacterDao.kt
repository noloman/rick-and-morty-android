package me.manulorenzo.rickandmorty.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import me.manulorenzo.rickandmorty.data.database.CharacterDao
import me.manulorenzo.rickandmorty.data.database.CharacterEntity

internal class FakeCharacterDao : CharacterDao {
    private val characters = MutableStateFlow(emptyMap<Int, CharacterEntity>())

    override fun observe(id: Int): Flow<CharacterEntity?> = characters.map { it[id] }

    override suspend fun upsert(character: CharacterEntity) {
        characters.value += character.id to character
    }
}
