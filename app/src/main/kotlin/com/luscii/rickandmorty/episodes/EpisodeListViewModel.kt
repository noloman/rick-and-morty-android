package com.luscii.rickandmorty.episodes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.luscii.rickandmorty.domain.model.RefreshError
import com.luscii.rickandmorty.domain.repository.EpisodeRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class EpisodeListUiState(
    val episodes: List<EpisodeItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: RefreshError? = null,
)

sealed interface EpisodeListAction {
    data object Refresh : EpisodeListAction
}

class EpisodeListViewModel(private val repository: EpisodeRepository) : ViewModel() {
    private val refreshState = MutableStateFlow(RefreshState(isLoading = true))

    // Reads the episodes again when a refresh ends, so a first load never looks like an empty list.
    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<EpisodeListUiState> = refreshState
        .flatMapLatest { (isLoading, error) ->
            repository.observeEpisodes().map { episodes ->
                EpisodeListUiState(episodes.map { it.toItem() }, isLoading, error)
            }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            EpisodeListUiState(isLoading = true),
        )

    init {
        refresh()
    }

    fun onAction(action: EpisodeListAction) {
        when (action) {
            EpisodeListAction.Refresh -> refresh()
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            refreshState.value = RefreshState(isLoading = true)
            refreshState.value = RefreshState(error = repository.refresh() as? RefreshError)
        }
    }

    private data class RefreshState(val isLoading: Boolean = false, val error: RefreshError? = null)
}
