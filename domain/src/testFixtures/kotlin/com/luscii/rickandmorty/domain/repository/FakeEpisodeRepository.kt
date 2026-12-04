package com.luscii.rickandmorty.domain.repository

import com.luscii.rickandmorty.domain.model.Episode
import com.luscii.rickandmorty.domain.model.RefreshResult
import java.time.Instant
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeEpisodeRepository : EpisodeRepository {
    private val episodes = MutableStateFlow(emptyList<Episode>())
    private val lastRefreshed = MutableStateFlow<Instant?>(null)

    /** The episodes a successful refresh stores. */
    var remoteEpisodes = emptyList<Episode>()

    var refreshResult: RefreshResult = RefreshResult.Success

    override fun observeEpisodes(): Flow<List<Episode>> = episodes

    override fun observeEpisode(id: Int): Flow<Episode?> =
        episodes.map { episodes -> episodes.find { it.id == id } }

    override fun observeLastRefreshed(): Flow<Instant?> = lastRefreshed

    override suspend fun refresh(): RefreshResult {
        delay(1) // Suspend like a real request, so tests can see the loading state.
        if (refreshResult == RefreshResult.Success) {
            episodes.value = remoteEpisodes
            lastRefreshed.value = Instant.EPOCH
        }
        return refreshResult
    }
}
