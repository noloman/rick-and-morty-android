package me.manulorenzo.rickandmorty.domain.repository

import java.time.Instant
import kotlinx.coroutines.flow.Flow
import me.manulorenzo.rickandmorty.domain.model.Episode
import me.manulorenzo.rickandmorty.domain.model.RefreshResult

interface EpisodeRepository {
    fun observeEpisodes(): Flow<List<Episode>>

    /** Emits null while the episode is not stored locally. */
    fun observeEpisode(id: Int): Flow<Episode?>

    /** Emits null until the first successful refresh. */
    fun observeLastRefreshed(): Flow<Instant?>

    suspend fun refresh(): RefreshResult
}
