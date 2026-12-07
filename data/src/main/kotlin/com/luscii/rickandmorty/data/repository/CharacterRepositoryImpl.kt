package com.luscii.rickandmorty.data.repository

import com.luscii.rickandmorty.data.database.CharacterDao
import com.luscii.rickandmorty.data.database.toDomain
import com.luscii.rickandmorty.data.network.RickAndMortyApi
import com.luscii.rickandmorty.data.network.toEntity
import com.luscii.rickandmorty.domain.model.Character
import com.luscii.rickandmorty.domain.model.RefreshResult
import com.luscii.rickandmorty.domain.repository.CharacterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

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
