package me.manulorenzo.rickandmorty.episodes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.manulorenzo.rickandmorty.R
import me.manulorenzo.rickandmorty.domain.model.RefreshError
import me.manulorenzo.rickandmorty.ui.Loading
import me.manulorenzo.rickandmorty.ui.RefreshErrorBar
import me.manulorenzo.rickandmorty.ui.RefreshErrorMessage
import me.manulorenzo.rickandmorty.ui.theme.RickAndMortyTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun EpisodeListScreen(
    onEpisodeClick: (Int) -> Unit,
    viewModel: EpisodeListViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    EpisodeListScreen(
        uiState = uiState,
        onAction = viewModel::onAction,
        onEpisodeClick = onEpisodeClick,
    )
}

@Composable
internal fun EpisodeListScreen(
    uiState: EpisodeListUiState,
    onAction: (EpisodeListAction) -> Unit,
    onEpisodeClick: (Int) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.episodes_title)) },
                actions = {
                    // The same refresh as a pull, for people who can't or don't use the gesture.
                    if (uiState.episodes.isNotEmpty()) {
                        IconButton(onClick = { onAction(EpisodeListAction.Refresh) }) {
                            Icon(
                                painterResource(R.drawable.ic_refresh),
                                stringResource(R.string.episodes_refresh),
                            )
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (uiState.error != null && uiState.episodes.isNotEmpty()) {
                RefreshErrorBar(uiState.error, onRetry = { onAction(EpisodeListAction.Refresh) })
            }
        },
    ) { innerPadding ->
        when {
            uiState.episodes.isNotEmpty() -> PullToRefreshBox(
                isRefreshing = uiState.isLoading,
                onRefresh = { onAction(EpisodeListAction.Refresh) },
                modifier = Modifier.padding(innerPadding),
            ) {
                EpisodeList(uiState.episodes, uiState.refreshedAgo, onEpisodeClick)
            }

            uiState.isLoading -> Loading(
                stringResource(R.string.episodes_loading),
                Modifier.padding(innerPadding),
            )

            else -> Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                if (uiState.error != null) {
                    RefreshErrorMessage(
                        error = uiState.error,
                        onRetry = { onAction(EpisodeListAction.Refresh) },
                    )
                } else {
                    Text(stringResource(R.string.episodes_empty))
                }
            }
        }
    }
}

@Composable
private fun EpisodeList(
    episodes: List<EpisodeItem>,
    refreshedAgo: RefreshedAgo?,
    onEpisodeClick: (Int) -> Unit,
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        if (refreshedAgo != null) {
            item {
                Text(
                    text = refreshedAgoText(refreshedAgo),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(episodes, key = { it.id }) { episode ->
            EpisodeRow(episode, onClick = { onEpisodeClick(episode.id) })
            HorizontalDivider()
        }
        item {
            val count = episodes.size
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
private fun refreshedAgoText(refreshedAgo: RefreshedAgo): String = when (refreshedAgo) {
    RefreshedAgo.JustNow -> stringResource(R.string.episodes_updated_just_now)

    is RefreshedAgo.Minutes ->
        pluralStringResource(
            R.plurals.episodes_updated_minutes_ago,
            refreshedAgo.count,
            refreshedAgo.count,
        )

    is RefreshedAgo.Hours ->
        pluralStringResource(
            R.plurals.episodes_updated_hours_ago,
            refreshedAgo.count,
            refreshedAgo.count,
        )

    is RefreshedAgo.Days ->
        pluralStringResource(
            R.plurals.episodes_updated_days_ago,
            refreshedAgo.count,
            refreshedAgo.count,
        )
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

@Preview
@Composable
private fun EpisodeListPreview() {
    val episodes = listOf(
        EpisodeItem(1, "Pilot", "02/12/2013", "S01E01"),
        EpisodeItem(2, "Lawnmower Dog", "09/12/2013", "S01E02"),
    )
    RickAndMortyTheme {
        EpisodeListScreen(
            EpisodeListUiState(episodes, refreshedAgo = RefreshedAgo.Minutes(5)),
            onAction = {},
            onEpisodeClick = {},
        )
    }
}

@Preview
@Composable
private fun EpisodeListRefreshingPreview() {
    val episodes = listOf(EpisodeItem(1, "Pilot", "02/12/2013", "S01E01"))
    RickAndMortyTheme {
        EpisodeListScreen(
            EpisodeListUiState(episodes, isLoading = true, refreshedAgo = RefreshedAgo.Hours(3)),
            onAction = {},
            onEpisodeClick = {},
        )
    }
}

@Preview
@Composable
private fun EpisodeListErrorPreview() {
    RickAndMortyTheme {
        EpisodeListScreen(
            EpisodeListUiState(error = RefreshError.Network),
            onAction = {},
            onEpisodeClick = {},
        )
    }
}

@Preview
@Preview(widthDp = 800, heightDp = 360)
@Preview(fontScale = 2f)
@Composable
private fun EpisodeListStoredErrorPreview() {
    val episodes = listOf(EpisodeItem(1, "Pilot", "02/12/2013", "S01E01"))
    RickAndMortyTheme {
        EpisodeListScreen(
            EpisodeListUiState(
                episodes,
                error = RefreshError.Network,
                refreshedAgo = RefreshedAgo.Days(2),
            ),
            onAction = {},
            onEpisodeClick = {},
        )
    }
}

@Preview
@Composable
private fun EpisodeListEmptyPreview() {
    RickAndMortyTheme {
        EpisodeListScreen(EpisodeListUiState(), onAction = {}, onEpisodeClick = {})
    }
}

@Preview
@Composable
private fun EpisodeListLoadingPreview() {
    RickAndMortyTheme {
        EpisodeListScreen(EpisodeListUiState(isLoading = true), onAction = {}, onEpisodeClick = {})
    }
}
