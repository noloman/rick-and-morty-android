package com.luscii.rickandmorty.data.repository

import com.luscii.rickandmorty.data.database.EpisodeDao
import com.luscii.rickandmorty.data.database.EpisodeEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal class FakeEpisodeDao : EpisodeDao() {
    private val episodes = MutableStateFlow(emptyList<EpisodeEntity>())

    override fun observeAll() = episodes

    override fun observe(id: Int) = episodes.map { stored -> stored.find { it.id == id } }

    override suspend fun deleteAll() {
        episodes.value = emptyList()
    }

    override suspend fun insertAll(episodes: List<EpisodeEntity>) {
        this.episodes.value += episodes
    }
}
