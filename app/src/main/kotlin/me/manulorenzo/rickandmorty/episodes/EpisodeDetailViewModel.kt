package me.manulorenzo.rickandmorty.episodes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import me.manulorenzo.rickandmorty.domain.repository.EpisodeRepository

data class EpisodeDetailUiState(
    val episode: EpisodeItem? = null,
    val characterIds: List<Int> = emptyList(),
    val isLoading: Boolean = false,
)

class EpisodeDetailViewModel(episodeId: Int, repository: EpisodeRepository) : ViewModel() {
    val uiState: StateFlow<EpisodeDetailUiState> = repository.observeEpisode(episodeId)
        .map { episode -> EpisodeDetailUiState(episode?.toItem(), episode?.characterIds.orEmpty()) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            EpisodeDetailUiState(isLoading = true),
        )
}
