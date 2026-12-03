package com.luscii.rickandmorty.data.repository

import com.luscii.rickandmorty.data.network.EpisodeDto
import com.luscii.rickandmorty.data.network.EpisodePageDto
import com.luscii.rickandmorty.data.network.PageInfoDto
import com.luscii.rickandmorty.domain.model.Episode
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EpisodeRepositoryImplTest {
    private val api = FakeRickAndMortyApi()
    private val repository = EpisodeRepositoryImpl(api, FakeEpisodeDao(), FakePreferences())

    @Test
    fun `refresh stores the episodes of every page`() = runTest {
        api.episodes = { page -> EpisodePageDto(PageInfoDto(pages = 3), listOf(episode(id = page))) }

        assertTrue(repository.refresh().isSuccess)

        assertEquals(listOf(1, 2, 3), repository.observeEpisodes().first().map { it.id })
        assertEquals(
            Episode(2, "Episode 2", LocalDate.of(2013, 12, 2), "S01E02", listOf(1, 35)),
            repository.observeEpisode(2).first(),
        )
        assertNull(repository.observeEpisode(4).first())
    }

    @Test
    fun `refresh stores the time`() = runTest {
        api.episodes = { EpisodePageDto(PageInfoDto(pages = 1), listOf(episode(id = 1))) }

        assertNull(repository.observeLastRefreshed().first())
        val before = Instant.now().truncatedTo(ChronoUnit.MILLIS)
        repository.refresh()
        assertTrue(repository.observeLastRefreshed().first()!! in before..Instant.now())
    }

    @Test
    fun `failure on a later page keeps the stored episodes and time`() = runTest {
        api.episodes = { EpisodePageDto(PageInfoDto(pages = 1), listOf(episode(id = 1))) }
        repository.refresh()
        val lastRefreshed = repository.observeLastRefreshed().first()

        api.episodes = { page ->
            if (page == 2) throw IOException()
            EpisodePageDto(PageInfoDto(pages = 2), listOf(episode(id = 9)))
        }

        assertTrue(repository.refresh().exceptionOrNull() is IOException)
        assertEquals(listOf(1), repository.observeEpisodes().first().map { it.id })
        assertEquals(lastRefreshed, repository.observeLastRefreshed().first())
    }

    @Test
    fun `cancellation is rethrown`() = runTest {
        api.episodes = { throw CancellationException() }

        val error = runCatching { repository.refresh() }.exceptionOrNull()

        assertTrue(error is CancellationException)
    }

    private fun episode(id: Int) = EpisodeDto(
        id = id,
        name = "Episode $id",
        airDate = "December 2, 2013",
        code = "S01E0$id",
        characterUrls = listOf(
            "https://rickandmortyapi.com/api/character/1",
            "https://rickandmortyapi.com/api/character/35",
        ),
    )
}
