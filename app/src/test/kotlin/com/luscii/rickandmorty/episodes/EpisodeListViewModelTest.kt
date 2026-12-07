package com.luscii.rickandmorty.episodes

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import com.luscii.rickandmorty.VirtualClock
import com.luscii.rickandmorty.domain.model.Episode
import com.luscii.rickandmorty.domain.model.RefreshError
import com.luscii.rickandmorty.domain.model.RefreshResult
import com.luscii.rickandmorty.domain.repository.EpisodeRepository
import com.luscii.rickandmorty.domain.repository.FakeEpisodeRepository
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EpisodeListViewModelTest {
    private val episodes = listOf(
        Episode(1, "Pilot", LocalDate.of(2013, 12, 2), "S01E01", listOf(1, 2)),
        Episode(2, "Lawnmower Dog", LocalDate.of(2013, 12, 9), "S01E02", listOf(1)),
    )
    private val items = episodes.map { it.toItem() }
    private val repository = FakeEpisodeRepository().apply { remoteEpisodes = episodes }

    // Virtual time starts at Instant.EPOCH, the refresh time the fake repository stores,
    // so a refresh is "just now" until a minute of virtual time has passed.
    private val dispatcher = StandardTestDispatcher()
    private val clock = VirtualClock(dispatcher.scheduler)

    private fun viewModel(repository: EpisodeRepository = this.repository) =
        EpisodeListViewModel(repository, clock)

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `loads the episodes when it starts`() = runTest {
        viewModel().uiState.test {
            assertEquals(EpisodeListUiState(isLoading = true), awaitItem())
            assertEquals(
                EpisodeListUiState(items, refreshedAgo = RefreshedAgo.JustNow),
                awaitLoaded(),
            )
        }
    }

    @Test
    fun `stops loading when there are no episodes`() = runTest {
        repository.remoteEpisodes = emptyList()

        viewModel().uiState.test {
            assertEquals(EpisodeListUiState(refreshedAgo = RefreshedAgo.JustNow), awaitLoaded())
        }
    }

    @Test
    fun `keeps loading until the stored episodes are read`() = runTest {
        val slowStorage = object : EpisodeRepository by repository {
            override fun observeEpisodes() = repository.observeEpisodes().onEach { delay(100) }
        }

        viewModel(slowStorage).uiState.test {
            assertEquals(
                EpisodeListUiState(items, refreshedAgo = RefreshedAgo.JustNow),
                awaitLoaded(),
            )
        }
    }

    @Test
    fun `keeps the episodes when a refresh fails`() = runTest {
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitLoaded()

            repository.refreshResult = RefreshError.Network
            viewModel.onAction(EpisodeListAction.Refresh)

            assertEquals(
                EpisodeListUiState(items, isLoading = true, refreshedAgo = RefreshedAgo.JustNow),
                awaitItem(),
            )
            assertEquals(
                EpisodeListUiState(
                    items,
                    error = RefreshError.Network,
                    refreshedAgo = RefreshedAgo.JustNow,
                ),
                awaitItem(),
            )
        }
    }

    @Test
    fun `clears the error and loads the episodes on retry`() = runTest {
        repository.refreshResult = RefreshError.Server
        val viewModel = viewModel()

        viewModel.uiState.test {
            assertEquals(EpisodeListUiState(error = RefreshError.Server), awaitLoaded())

            repository.refreshResult = RefreshResult.Success
            viewModel.onAction(EpisodeListAction.Refresh)

            assertEquals(EpisodeListUiState(isLoading = true), awaitItem())
            assertEquals(
                EpisodeListUiState(items, refreshedAgo = RefreshedAgo.JustNow),
                awaitLoaded(),
            )
        }
    }

    @Test
    fun `ignores a second refresh while one is running`() = runTest {
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitLoaded()

            // A pull, then a second pull before the first one has finished.
            viewModel.onAction(EpisodeListAction.Refresh)
            viewModel.onAction(EpisodeListAction.Refresh)
            awaitLoaded()
        }
        // The refresh at start and the first pull.
        assertEquals(2, repository.refreshCount)
    }

    @Test
    fun `has no updated time before the first successful refresh`() = runTest {
        repository.refreshResult = RefreshError.Network

        viewModel().uiState.test {
            assertEquals(null, awaitLoaded().refreshedAgo)
        }
    }

    @Test
    fun `moves the updated time on every minute`() = runTest {
        viewModel().uiState.test {
            assertEquals(RefreshedAgo.JustNow, awaitLoaded().refreshedAgo)

            // Each tick waits a minute of virtual time, which moves the clock too.
            assertEquals(RefreshedAgo.Minutes(1), awaitItem().refreshedAgo)
            assertEquals(RefreshedAgo.Minutes(2), awaitItem().refreshedAgo)
        }
    }

    @Test
    fun `shows the time of a refresh it did not start itself`() = runTest {
        viewModel().uiState.test {
            awaitLoaded()

            // As if the background refresh had just stored a time.
            repository.lastRefreshed.value = Instant.EPOCH - Duration.ofHours(2)

            assertEquals(RefreshedAgo.Hours(2), awaitItem().refreshedAgo)
        }
    }

    @Test
    fun `shows the right time when the screen comes back hours later`() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            assertEquals(RefreshedAgo.JustNow, awaitLoaded().refreshedAgo)
        }

        // Two hours away. The ticker stops 5 seconds after the screen stops collecting.
        advanceTimeBy(2.hours + 5.seconds)

        viewModel.uiState.test {
            // A StateFlow first replays its last value, from before the break.
            assertEquals(RefreshedAgo.JustNow, awaitItem().refreshedAgo)
            assertEquals(RefreshedAgo.Hours(2), awaitItem().refreshedAgo)
        }
        // Only the refresh at start: the new time came from the clock.
        assertEquals(1, repository.refreshCount)
    }

    private suspend fun ReceiveTurbine<EpisodeListUiState>.awaitLoaded(): EpisodeListUiState {
        var state = awaitItem()
        while (state.isLoading) state = awaitItem()
        return state
    }
}
