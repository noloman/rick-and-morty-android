package com.luscii.rickandmorty.episodes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.luscii.rickandmorty.domain.model.RefreshError
import com.luscii.rickandmorty.domain.repository.EpisodeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class EpisodeListUiState(
    val episodes: List<EpisodeItem> = emptyList(),
    val error: RefreshError? = null,
)

sealed interface EpisodeListAction {
    data object Refresh : EpisodeListAction
}

class EpisodeListViewModel(private val repository: EpisodeRepository) : ViewModel() {
    private val error = MutableStateFlow<RefreshError?>(null)

    val uiState: StateFlow<EpisodeListUiState> =
        combine(repository.observeEpisodes(), error) { episodes, error ->
            EpisodeListUiState(episodes.map { it.toItem() }, error)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EpisodeListUiState())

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
            error.value = null
            error.value = repository.refresh() as? RefreshError
        }
    }
}
