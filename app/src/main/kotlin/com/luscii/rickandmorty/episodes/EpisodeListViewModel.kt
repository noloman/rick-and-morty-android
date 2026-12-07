package com.luscii.rickandmorty.episodes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.luscii.rickandmorty.domain.model.RefreshError
import com.luscii.rickandmorty.domain.repository.EpisodeRepository
import java.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class EpisodeListUiState(
    val episodes: List<EpisodeItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: RefreshError? = null,
    /** Null until the first successful refresh. */
    val refreshedAgo: RefreshedAgo? = null,
)

sealed interface EpisodeListAction {
    data object Refresh : EpisodeListAction
}

class EpisodeListViewModel(private val repository: EpisodeRepository, private val clock: Clock) :
    ViewModel() {
    private val refreshState = MutableStateFlow(RefreshState(isLoading = true))
    private var refreshJob: Job? = null

    // The time now, and again every minute, so "Updated 5 minutes ago" moves on while the screen is open.
    // It only ticks while the screen collects uiState.
    // It reads the clock on every tick rather than counting ticks, because delay pauses while the phone sleeps.
    private val now = flow {
        while (true) {
            emit(clock.instant())
            delay(60_000.milliseconds)
        }
    }

    // Reads the stored time, so a background refresh updates the line too.
    private val refreshedAgo =
        combine(repository.observeLastRefreshed(), now) { lastRefreshed, now ->
            lastRefreshed?.let { refreshedAgo(it, now) }
        }

    // Reads the episodes again when a refresh ends, so a first load never looks like an empty list.
    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<EpisodeListUiState> = refreshState
        .flatMapLatest { (isLoading, error) ->
            combine(repository.observeEpisodes(), refreshedAgo) { episodes, refreshedAgo ->
                EpisodeListUiState(episodes.map { it.toItem() }, isLoading, error, refreshedAgo)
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

    // A pull or a Retry while a refresh is still running does nothing, so only one request runs at a time.
    private fun refresh() {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            refreshState.value = RefreshState(isLoading = true)
            refreshState.value = RefreshState(error = repository.refresh() as? RefreshError)
        }
    }

    private data class RefreshState(val isLoading: Boolean = false, val error: RefreshError? = null)
}
