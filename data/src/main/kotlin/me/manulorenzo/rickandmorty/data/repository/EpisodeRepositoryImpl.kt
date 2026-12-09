package me.manulorenzo.rickandmorty.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import java.time.Clock
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import me.manulorenzo.rickandmorty.data.database.EpisodeDao
import me.manulorenzo.rickandmorty.data.database.toDomain
import me.manulorenzo.rickandmorty.data.network.RickAndMortyApi
import me.manulorenzo.rickandmorty.data.network.toEntity
import me.manulorenzo.rickandmorty.domain.model.Episode
import me.manulorenzo.rickandmorty.domain.model.RefreshError
import me.manulorenzo.rickandmorty.domain.model.RefreshResult
import me.manulorenzo.rickandmorty.domain.repository.EpisodeRepository

private val LAST_REFRESHED = longPreferencesKey("episodes_last_refreshed")

internal class EpisodeRepositoryImpl(
    private val api: RickAndMortyApi,
    private val episodeDao: EpisodeDao,
    private val preferences: DataStore<Preferences>,
    private val clock: Clock,
) : EpisodeRepository {
    private val refreshMutex = Mutex()

    override fun observeEpisodes(): Flow<List<Episode>> =
        episodeDao.observeAll().map { episodes -> episodes.map { it.toDomain() } }

    override fun observeEpisode(id: Int): Flow<Episode?> =
        episodeDao.observe(id).map { it?.toDomain() }

    override fun observeLastRefreshed(): Flow<Instant?> =
        preferences.data.map { it[LAST_REFRESHED]?.let(Instant::ofEpochMilli) }

    override suspend fun refresh(): RefreshResult = refreshMutex.withLock {
        fetchAndSave(
            fetch = {
                val firstPage = api.getEpisodes(page = 1)
                val otherPages = (2..firstPage.info.pages).map { api.getEpisodes(page = it) }
                (listOf(firstPage) + otherPages).flatMap { it.results }
            },
            save = { episodes ->
                episodeDao.replaceAll(episodes.map { it.toEntity() })
                preferences.edit { it[LAST_REFRESHED] = clock.millis() }
            },
        ).let {
            // The list always exists, so a 404 here is a server problem that Retry may fix.
            if (it == RefreshError.NotFound) RefreshError.Server else it
        }
    }
}
