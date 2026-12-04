package com.luscii.rickandmorty.domain.repository

import com.luscii.rickandmorty.domain.model.Episode
import com.luscii.rickandmorty.domain.model.RefreshResult
import java.time.Instant
import kotlinx.coroutines.flow.Flow

interface EpisodeRepository {
    fun observeEpisodes(): Flow<List<Episode>>

    /** Emits null while the episode is not stored locally. */
    fun observeEpisode(id: Int): Flow<Episode?>

    /** Emits null until the first successful refresh. */
    fun observeLastRefreshed(): Flow<Instant?>

    suspend fun refresh(): RefreshResult
}
