package me.manulorenzo.rickandmorty.characters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import me.manulorenzo.rickandmorty.domain.export.CharacterExporter
import me.manulorenzo.rickandmorty.domain.export.ExportResult
import me.manulorenzo.rickandmorty.domain.model.Character
import me.manulorenzo.rickandmorty.domain.model.RefreshError
import me.manulorenzo.rickandmorty.domain.repository.CharacterRepository

/** Still loading while there is neither a character nor an error. */
data class CharacterDetailUiState(
    val character: Character? = null,
    val error: RefreshError? = null,
    /** The last export, until the screen has shown it. */
    val exportResult: ExportResult? = null,
)

sealed interface CharacterDetailAction {
    data object Refresh : CharacterDetailAction
    data object Export : CharacterDetailAction
    data object ExportResultShown : CharacterDetailAction
}

class CharacterDetailViewModel(
    private val characterId: Int,
    private val repository: CharacterRepository,
    private val exporter: CharacterExporter,
) : ViewModel() {
    private val error = MutableStateFlow<RefreshError?>(null)
    private val exportResult = MutableStateFlow<ExportResult?>(null)
    private var refreshJob: Job? = null
    private var exportJob: Job? = null

    val uiState: StateFlow<CharacterDetailUiState> =
        combine(
            repository.observeCharacter(characterId),
            error,
            exportResult,
            ::CharacterDetailUiState,
        )
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                CharacterDetailUiState(),
            )

    init {
        refresh()
    }

    fun onAction(action: CharacterDetailAction) {
        when (action) {
            CharacterDetailAction.Refresh -> refresh()
            CharacterDetailAction.Export -> export()
            CharacterDetailAction.ExportResultShown -> exportResult.value = null
        }
    }

    /** A second tap while a refresh runs does nothing, so two requests can't race over [error]. */
    private fun refresh() {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            error.value = null
            error.value = repository.refreshCharacter(characterId) as? RefreshError
        }
    }

    /** A second tap while the file is being written does nothing, so one tap makes one file. */
    private fun export() {
        if (exportJob?.isActive == true) return
        val character = uiState.value.character ?: return
        exportJob = viewModelScope.launch {
            exportResult.value = exporter.export(character)
        }
    }
}
