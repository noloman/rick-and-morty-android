package me.manulorenzo.rickandmorty.domain.repository

import java.time.Instant
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import me.manulorenzo.rickandmorty.domain.model.Episode
import me.manulorenzo.rickandmorty.domain.model.RefreshResult

class FakeEpisodeRepository : EpisodeRepository {
    private val episodes = MutableStateFlow(emptyList<Episode>())

    /** The stored refresh time. Tests can set it, like a background refresh would. */
    val lastRefreshed = MutableStateFlow<Instant?>(null)

    /** The episodes a successful refresh stores. */
    var remoteEpisodes = emptyList<Episode>()

    var refreshResult: RefreshResult = RefreshResult.Success

    /** How many times refresh was called. */
    var refreshCount = 0
        private set

    override fun observeEpisodes(): Flow<List<Episode>> = episodes

    override fun observeEpisode(id: Int): Flow<Episode?> =
        episodes.map { episodes -> episodes.find { it.id == id } }

    override fun observeLastRefreshed(): Flow<Instant?> = lastRefreshed

    override suspend fun refresh(): RefreshResult {
        refreshCount++
        delay(1.milliseconds) // Suspend like a real request, so tests can see the loading state.
        if (refreshResult == RefreshResult.Success) {
            episodes.value = remoteEpisodes
            lastRefreshed.value = Instant.EPOCH
        }
        return refreshResult
    }
}
