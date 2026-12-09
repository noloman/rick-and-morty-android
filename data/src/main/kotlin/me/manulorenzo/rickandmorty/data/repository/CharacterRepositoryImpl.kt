package me.manulorenzo.rickandmorty.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import me.manulorenzo.rickandmorty.data.database.CharacterDao
import me.manulorenzo.rickandmorty.data.database.toDomain
import me.manulorenzo.rickandmorty.data.network.RickAndMortyApi
import me.manulorenzo.rickandmorty.data.network.toEntity
import me.manulorenzo.rickandmorty.domain.model.Character
import me.manulorenzo.rickandmorty.domain.model.RefreshResult
import me.manulorenzo.rickandmorty.domain.repository.CharacterRepository

internal class CharacterRepositoryImpl(
    private val api: RickAndMortyApi,
    private val characterDao: CharacterDao,
) : CharacterRepository {
    override fun observeCharacter(id: Int): Flow<Character?> =
        characterDao.observe(id).map { it?.toDomain() }

    override suspend fun refreshCharacter(id: Int): RefreshResult = fetchAndSave(
        fetch = { api.getCharacter(id).toEntity() },
        save = characterDao::upsert,
    )
}
