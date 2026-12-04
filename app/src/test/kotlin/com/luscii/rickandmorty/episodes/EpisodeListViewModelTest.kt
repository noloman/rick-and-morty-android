package com.luscii.rickandmorty.episodes

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import com.luscii.rickandmorty.domain.model.Episode
import com.luscii.rickandmorty.domain.model.RefreshError
import com.luscii.rickandmorty.domain.model.RefreshResult
import com.luscii.rickandmorty.domain.repository.EpisodeRepository
import com.luscii.rickandmorty.domain.repository.FakeEpisodeRepository
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.test.StandardTestDispatcher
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

    @Before
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `loads the episodes when it starts`() = runTest {
        EpisodeListViewModel(repository).uiState.test {
            assertEquals(EpisodeListUiState(isLoading = true), awaitItem())
            assertEquals(EpisodeListUiState(items), awaitLoaded())
        }
    }

    @Test
    fun `stops loading when there are no episodes`() = runTest {
        repository.remoteEpisodes = emptyList()

        EpisodeListViewModel(repository).uiState.test {
            assertEquals(EpisodeListUiState(), awaitLoaded())
        }
    }

    @Test
    fun `keeps loading until the stored episodes are read`() = runTest {
        val slowStorage = object : EpisodeRepository by repository {
            override fun observeEpisodes() = repository.observeEpisodes().onEach { delay(100) }
        }

        EpisodeListViewModel(slowStorage).uiState.test {
            assertEquals(EpisodeListUiState(items), awaitLoaded())
        }
    }

    @Test
    fun `keeps the episodes when a refresh fails`() = runTest {
        val viewModel = EpisodeListViewModel(repository)

        viewModel.uiState.test {
            awaitLoaded()

            repository.refreshResult = RefreshError.Network
            viewModel.onAction(EpisodeListAction.Refresh)

            assertEquals(EpisodeListUiState(items, isLoading = true), awaitItem())
            assertEquals(EpisodeListUiState(items, error = RefreshError.Network), awaitItem())
        }
    }

    @Test
    fun `clears the error and loads the episodes on retry`() = runTest {
        repository.refreshResult = RefreshError.Server
        val viewModel = EpisodeListViewModel(repository)

        viewModel.uiState.test {
            assertEquals(EpisodeListUiState(error = RefreshError.Server), awaitLoaded())

            repository.refreshResult = RefreshResult.Success
            viewModel.onAction(EpisodeListAction.Refresh)

            assertEquals(EpisodeListUiState(isLoading = true), awaitItem())
            assertEquals(EpisodeListUiState(items), awaitLoaded())
        }
    }

    private suspend fun ReceiveTurbine<EpisodeListUiState>.awaitLoaded(): EpisodeListUiState {
        var state = awaitItem()
        while (state.isLoading) state = awaitItem()
        return state
    }
}
