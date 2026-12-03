package com.luscii.rickandmorty.domain.repository

import com.luscii.rickandmorty.domain.model.Episode
import java.time.Instant
import kotlinx.coroutines.flow.Flow

interface EpisodeRepository {
    fun observeEpisodes(): Flow<List<Episode>>

    /** Emits null while the episode is not stored locally. */
    fun observeEpisode(id: Int): Flow<Episode?>

    /** Emits null until the first successful refresh. */
    fun observeLastRefreshed(): Flow<Instant?>

    /** Returns a failure when the refresh fails. Cancellation is rethrown, never wrapped in the result. */
    suspend fun refresh(): Result<Unit>
}
