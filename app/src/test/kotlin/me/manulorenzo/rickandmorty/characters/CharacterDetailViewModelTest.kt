package me.manulorenzo.rickandmorty.characters

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import me.manulorenzo.rickandmorty.domain.export.CharacterExporter
import me.manulorenzo.rickandmorty.domain.export.ExportResult
import me.manulorenzo.rickandmorty.domain.export.FakeCharacterExporter
import me.manulorenzo.rickandmorty.domain.model.Character
import me.manulorenzo.rickandmorty.domain.model.CharacterStatus
import me.manulorenzo.rickandmorty.domain.model.RefreshError
import me.manulorenzo.rickandmorty.domain.model.RefreshResult
import me.manulorenzo.rickandmorty.domain.repository.CharacterRepository
import me.manulorenzo.rickandmorty.domain.repository.FakeCharacterRepository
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
class CharacterDetailViewModelTest : KoinTest {
    private val rick =
        Character(1, "Rick Sanchez", CharacterStatus.ALIVE, "Human", "Earth (C-137)", "", 51)
    private val morty =
        Character(2, "Morty Smith", CharacterStatus.ALIVE, "Human", "unknown", "", 51)
    private val repository = FakeCharacterRepository().apply {
        remoteCharacters =
            listOf(rick, morty)
    }
    private val exporter = FakeCharacterExporter()

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        startKoin {
            modules(
                charactersModule,
                module {
                    single<CharacterRepository> { repository }
                    single<CharacterExporter> { exporter }
                },
            )
        }
    }

    @After
    fun tearDown() {
        stopKoin()
        Dispatchers.resetMain()
    }

    @Test
    fun `loads the chosen character`() = runTest {
        viewModel(characterId = 2).uiState.test {
            assertEquals(CharacterDetailUiState(), awaitItem())
            assertEquals(CharacterDetailUiState(morty), awaitItem())
        }
    }

    @Test
    fun `retry after an error loads the character`() = runTest {
        repository.refreshResult = RefreshError.Network
        val viewModel = viewModel(characterId = 1)

        viewModel.uiState.test {
            assertEquals(CharacterDetailUiState(), awaitItem())
            assertEquals(CharacterDetailUiState(error = RefreshError.Network), awaitItem())

            repository.refreshResult = RefreshResult.Success
            viewModel.onAction(CharacterDetailAction.Refresh)

            assertEquals(CharacterDetailUiState(), awaitItem())
            assertEquals(CharacterDetailUiState(rick), awaitItem())
        }
    }

    @Test
    fun `failed refresh keeps showing the stored character`() = runTest {
        repository.refreshCharacter(1)
        repository.refreshResult = RefreshError.Server

        viewModel(characterId = 1).uiState.test {
            assertEquals(CharacterDetailUiState(), awaitItem())
            assertEquals(CharacterDetailUiState(rick), awaitItem())
            assertEquals(CharacterDetailUiState(rick, RefreshError.Server), awaitItem())
        }
    }

    @Test
    fun `shows not found for a character the server does not know`() = runTest {
        repository.refreshResult = RefreshError.NotFound

        viewModel(characterId = 99).uiState.test {
            assertEquals(CharacterDetailUiState(), awaitItem())
            assertEquals(CharacterDetailUiState(error = RefreshError.NotFound), awaitItem())
        }
    }

    @Test
    fun `a second retry while one runs sends no extra request`() = runTest {
        repository.refreshResult = RefreshError.Network
        val viewModel = viewModel(characterId = 1)
        advanceUntilIdle()

        viewModel.onAction(CharacterDetailAction.Refresh)
        viewModel.onAction(CharacterDetailAction.Refresh)
        advanceUntilIdle()

        assertEquals(2, repository.refreshCount)
    }

    @Test
    fun `export saves the shown character until the screen has shown the result`() = runTest {
        val viewModel = viewModel(characterId = 1)

        viewModel.uiState.test {
            assertEquals(CharacterDetailUiState(), awaitItem())
            assertEquals(CharacterDetailUiState(rick), awaitItem())

            viewModel.onAction(CharacterDetailAction.Export)
            assertEquals(CharacterDetailUiState(rick, exportResult = exporter.result), awaitItem())
            assertEquals(listOf(rick), exporter.exported)

            viewModel.onAction(CharacterDetailAction.ExportResultShown)
            assertEquals(CharacterDetailUiState(rick), awaitItem())
        }
    }

    @Test
    fun `a failed export is reported`() = runTest {
        exporter.result = ExportResult.Failed
        val viewModel = viewModel(characterId = 1)

        viewModel.uiState.test {
            assertEquals(CharacterDetailUiState(), awaitItem())
            assertEquals(CharacterDetailUiState(rick), awaitItem())

            viewModel.onAction(CharacterDetailAction.Export)
            assertEquals(
                CharacterDetailUiState(rick, exportResult = ExportResult.Failed),
                awaitItem(),
            )
        }
    }

    @Test
    fun `a second failed export is reported again`() = runTest {
        exporter.result = ExportResult.Failed
        val viewModel = viewModel(characterId = 1)

        viewModel.uiState.test {
            assertEquals(CharacterDetailUiState(), awaitItem())
            assertEquals(CharacterDetailUiState(rick), awaitItem())

            viewModel.onAction(CharacterDetailAction.Export)
            assertEquals(
                CharacterDetailUiState(rick, exportResult = ExportResult.Failed),
                awaitItem(),
            )
            viewModel.onAction(CharacterDetailAction.ExportResultShown)
            assertEquals(CharacterDetailUiState(rick), awaitItem())

            viewModel.onAction(CharacterDetailAction.Export)
            assertEquals(
                CharacterDetailUiState(rick, exportResult = ExportResult.Failed),
                awaitItem(),
            )
        }
        assertEquals(listOf(rick, rick), exporter.exported)
    }

    @Test
    fun `export before the character has loaded does nothing`() = runTest {
        repository.refreshResult = RefreshError.Network
        val viewModel = viewModel(characterId = 1)

        viewModel.uiState.test {
            assertEquals(CharacterDetailUiState(), awaitItem())
            assertEquals(CharacterDetailUiState(error = RefreshError.Network), awaitItem())

            viewModel.onAction(CharacterDetailAction.Export)
            advanceUntilIdle()
            expectNoEvents()
        }
        assertEquals(emptyList<Character>(), exporter.exported)
    }

    @Test
    fun `a second export tap while one runs writes no extra file`() = runTest {
        val viewModel = viewModel(characterId = 1)

        viewModel.uiState.test {
            assertEquals(CharacterDetailUiState(), awaitItem())
            assertEquals(CharacterDetailUiState(rick), awaitItem())

            viewModel.onAction(CharacterDetailAction.Export)
            viewModel.onAction(CharacterDetailAction.Export)
            assertEquals(CharacterDetailUiState(rick, exportResult = exporter.result), awaitItem())
        }
        assertEquals(listOf(rick), exporter.exported)
    }

    private fun viewModel(characterId: Int) = get<CharacterDetailViewModel> {
        parametersOf(characterId)
    }
}
