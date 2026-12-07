package com.luscii.rickandmorty.characters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.luscii.rickandmorty.domain.model.Character
import com.luscii.rickandmorty.domain.model.RefreshError
import com.luscii.rickandmorty.domain.repository.CharacterRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Still loading while there is neither a character nor an error. */
data class CharacterDetailUiState(
    val character: Character? = null,
    val error: RefreshError? = null,
)

sealed interface CharacterDetailAction {
    data object Refresh : CharacterDetailAction
}

class CharacterDetailViewModel(
    private val characterId: Int,
    private val repository: CharacterRepository,
) : ViewModel() {
    private val error = MutableStateFlow<RefreshError?>(null)

    val uiState: StateFlow<CharacterDetailUiState> =
        combine(repository.observeCharacter(characterId), error, ::CharacterDetailUiState)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CharacterDetailUiState())

    init {
        refresh()
    }

    fun onAction(action: CharacterDetailAction) {
        when (action) {
            CharacterDetailAction.Refresh -> refresh()
        }
    }

    private var refreshJob: Job? = null

    /** A second tap while a refresh runs does nothing, so two requests can't race over [error]. */
    private fun refresh() {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            error.value = null
            error.value = repository.refreshCharacter(characterId) as? RefreshError
        }
    }
}
