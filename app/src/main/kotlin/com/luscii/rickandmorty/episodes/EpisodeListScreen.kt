package com.luscii.rickandmorty.episodes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.luscii.rickandmorty.R
import com.luscii.rickandmorty.domain.model.RefreshError
import com.luscii.rickandmorty.ui.theme.RickAndMortyTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun EpisodeListScreen(onEpisodeClick: (Int) -> Unit, viewModel: EpisodeListViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    EpisodeListScreen(uiState = uiState, onAction = viewModel::onAction, onEpisodeClick = onEpisodeClick)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EpisodeListScreen(
    uiState: EpisodeListUiState,
    onAction: (EpisodeListAction) -> Unit,
    onEpisodeClick: (Int) -> Unit,
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.episodes_title)) }) },
    ) { innerPadding ->
        when {
            uiState.episodes.isNotEmpty() -> EpisodeList(uiState, onAction, onEpisodeClick, innerPadding)

            uiState.isLoading -> Loading(Modifier.padding(innerPadding))

            else -> Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                if (uiState.error != null) {
                    RefreshErrorMessage(uiState.error, onRetry = { onAction(EpisodeListAction.Refresh) })
                } else {
                    Text(stringResource(R.string.episodes_empty))
                }
            }
        }
    }
}

@Composable
private fun EpisodeList(
    uiState: EpisodeListUiState,
    onAction: (EpisodeListAction) -> Unit,
    onEpisodeClick: (Int) -> Unit,
    contentPadding: PaddingValues,
) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = contentPadding) {
        if (uiState.error != null) {
            item {
                RefreshErrorMessage(uiState.error, onRetry = { onAction(EpisodeListAction.Refresh) })
            }
        }
        items(uiState.episodes, key = { it.id }) { episode ->
            EpisodeRow(episode, onClick = { onEpisodeClick(episode.id) })
            HorizontalDivider()
        }
        item {
            val count = uiState.episodes.size
            Text(
                text = pluralStringResource(R.plurals.episodes_end_of_list, count, count),
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun EpisodeRow(episode: EpisodeItem, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        supportingContent = {
            Text(episode.airDate ?: stringResource(R.string.episode_air_date_unknown))
        },
        trailingContent = { Text(episode.code) },
    ) {
        Text(episode.name)
    }
}

@Composable
private fun Loading(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.episodes_loading)
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(Modifier.semantics { contentDescription = description })
    }
}

@Composable
private fun RefreshErrorMessage(error: RefreshError, onRetry: () -> Unit) {
    val message = when (error) {
        RefreshError.Network -> R.string.refresh_error_network
        RefreshError.Server -> R.string.refresh_error_server
        is RefreshError.Unknown -> R.string.refresh_error_unknown
    }
    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(message),
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            textAlign = TextAlign.Center,
        )
        Button(onClick = onRetry) { Text(stringResource(R.string.retry)) }
    }
}

@Preview
@Composable
private fun EpisodeListPreview() {
    val episodes = listOf(
        EpisodeItem(1, "Pilot", "02/12/2013", "S01E01"),
        EpisodeItem(2, "Lawnmower Dog", "09/12/2013", "S01E02"),
    )
    RickAndMortyTheme {
        EpisodeListScreen(EpisodeListUiState(episodes), onAction = {}, onEpisodeClick = {})
    }
}

@Preview
@Composable
private fun EpisodeListErrorPreview() {
    RickAndMortyTheme {
        EpisodeListScreen(EpisodeListUiState(error = RefreshError.Network), onAction = {}, onEpisodeClick = {})
    }
}

@Preview
@Composable
private fun EpisodeListEmptyPreview() {
    RickAndMortyTheme {
        EpisodeListScreen(EpisodeListUiState(), onAction = {}, onEpisodeClick = {})
    }
}
