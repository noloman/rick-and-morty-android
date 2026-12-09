package me.manulorenzo.rickandmorty.data.repository

import java.io.IOException
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import me.manulorenzo.rickandmorty.data.network.EpisodeDto
import me.manulorenzo.rickandmorty.data.network.EpisodePageDto
import me.manulorenzo.rickandmorty.data.network.PageInfoDto
import me.manulorenzo.rickandmorty.domain.model.Episode
import me.manulorenzo.rickandmorty.domain.model.RefreshError
import me.manulorenzo.rickandmorty.domain.model.RefreshResult
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class EpisodeRepositoryImplTest {
    private val api = FakeRickAndMortyApi()
    private val preferences = FakePreferences()
    private val dao = FakeEpisodeDao()
    private val refreshTime = Instant.parse("2026-12-07T12:00:00Z")
    private val repository = repository(at = refreshTime)

    // Every repository shares the same fakes, so one made later sees what an earlier one stored.
    private fun repository(at: Instant) =
        EpisodeRepositoryImpl(api, dao, preferences, Clock.fixed(at, ZoneOffset.UTC))

    @Test
    fun `refresh stores the episodes of every page`() = runTest {
        api.episodes =
            { page -> EpisodePageDto(PageInfoDto(pages = 3), listOf(episode(id = page))) }

        assertEquals(RefreshResult.Success, repository.refresh())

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
        repository.refresh()
        assertEquals(refreshTime, repository.observeLastRefreshed().first())
    }

    @Test
    fun `failure on a later page keeps the stored episodes and time`() = runTest {
        api.episodes = { EpisodePageDto(PageInfoDto(pages = 1), listOf(episode(id = 1))) }
        repository.refresh()

        api.episodes = { page ->
            if (page == 2) throw IOException()
            EpisodePageDto(PageInfoDto(pages = 2), listOf(episode(id = 9)))
        }
        // An hour later, so a time stored by the failed refresh would show.
        val anHourLater = repository(at = refreshTime + Duration.ofHours(1))

        assertEquals(RefreshError.Network, anHourLater.refresh())
        assertEquals(listOf(1), anHourLater.observeEpisodes().first().map { it.id })
        assertEquals(refreshTime, anHourLater.observeLastRefreshed().first())
    }

    @Test
    fun `refreshes do not overlap`() = runTest {
        val events = mutableListOf<String>()
        api.episodes = {
            events += "start"
            delay(100)
            events += "end"
            EpisodePageDto(PageInfoDto(pages = 1), listOf(episode(id = 1)))
        }

        List(2) { launch { repository.refresh() } }.joinAll()

        assertEquals(listOf("start", "end", "start", "end"), events)
    }

    @Test
    fun `a 404 on the list is a server error so Retry stays`() = runTest {
        api.episodes = { throw HttpException(Response.error<Unit>(404, "".toResponseBody())) }

        assertEquals(RefreshError.Server, repository.refresh())
    }

    @Test
    fun `storage failure is not a network error`() = runTest {
        val diskFull = IOException()
        api.episodes = { EpisodePageDto(PageInfoDto(pages = 1), listOf(episode(id = 1))) }
        preferences.updateError = diskFull

        assertEquals(RefreshError.Unknown(diskFull), repository.refresh())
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
