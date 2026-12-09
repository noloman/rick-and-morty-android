package me.manulorenzo.rickandmorty.episodes

import app.cash.turbine.test
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import me.manulorenzo.rickandmorty.domain.model.Episode
import me.manulorenzo.rickandmorty.domain.repository.EpisodeRepository
import me.manulorenzo.rickandmorty.domain.repository.FakeEpisodeRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import org.koin.test.KoinTest
import org.koin.test.get

@OptIn(ExperimentalCoroutinesApi::class)
class EpisodeDetailViewModelTest : KoinTest {
    private val pilot = Episode(1, "Pilot", LocalDate.of(2013, 12, 2), "S01E01", listOf(1, 2))
    private val lawnmowerDog =
        Episode(2, "Lawnmower Dog", LocalDate.of(2013, 12, 9), "S01E02", listOf(1, 38))
    private val noCharacters =
        Episode(3, "Anatomy Park", LocalDate.of(2013, 12, 16), "S01E03", emptyList())
    private val repository = FakeEpisodeRepository().apply {
        remoteEpisodes =
            listOf(pilot, lawnmowerDog, noCharacters)
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        startKoin {
            modules(episodesModule, module { single<EpisodeRepository> { repository } })
        }
    }

    @After
    fun tearDown() {
        stopKoin()
        Dispatchers.resetMain()
    }

    @Test
    fun `shows the chosen episode and its characters`() = runTest {
        repository.refresh()

        viewModel(episodeId = 2).uiState.test {
            assertEquals(EpisodeDetailUiState(isLoading = true), awaitItem())
            assertEquals(EpisodeDetailUiState(lawnmowerDog.toItem(), listOf(1, 38)), awaitItem())
        }
    }

    @Test
    fun `shows an episode without characters`() = runTest {
        repository.refresh()

        viewModel(episodeId = 3).uiState.test {
            assertEquals(EpisodeDetailUiState(isLoading = true), awaitItem())
            assertEquals(EpisodeDetailUiState(noCharacters.toItem(), emptyList()), awaitItem())
        }
    }

    @Test
    fun `has no episode when it is not stored`() = runTest {
        viewModel(episodeId = 4).uiState.test {
            assertEquals(EpisodeDetailUiState(isLoading = true), awaitItem())
            assertEquals(EpisodeDetailUiState(), awaitItem())
        }
    }

    private fun viewModel(episodeId: Int) = get<EpisodeDetailViewModel> { parametersOf(episodeId) }
}
