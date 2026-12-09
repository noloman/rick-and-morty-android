package me.manulorenzo.rickandmorty.episodes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.manulorenzo.rickandmorty.R
import me.manulorenzo.rickandmorty.ui.theme.RickAndMortyTheme

@Composable
fun EpisodeDetailScreen(
    onCharacterClick: (Int) -> Unit,
    onBack: () -> Unit,
    viewModel: EpisodeDetailViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    EpisodeDetailScreen(uiState = uiState, onCharacterClick = onCharacterClick, onBack = onBack)
}

@Composable
internal fun EpisodeDetailScreen(
    uiState: EpisodeDetailUiState,
    onCharacterClick: (Int) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.episode?.code.orEmpty()) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painterResource(R.drawable.ic_arrow_back),
                            stringResource(R.string.back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        if (uiState.episode != null) {
            EpisodeDetail(uiState.episode, uiState.characterIds, onCharacterClick, innerPadding)
        } else if (!uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(stringResource(R.string.episode_not_found))
            }
        }
    }
}

@Composable
private fun EpisodeDetail(
    episode: EpisodeItem,
    characterIds: List<Int>,
    onCharacterClick: (Int) -> Unit,
    contentPadding: PaddingValues,
) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = contentPadding) {
        item {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = episode.name,
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(episode.airDate ?: stringResource(R.string.episode_air_date_unknown))
                Text(
                    text = stringResource(R.string.episode_characters),
                    modifier = Modifier
                        .padding(top = 20.dp)
                        .semantics { heading() },
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
        if (characterIds.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.episode_no_characters),
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
        items(characterIds) { id ->
            ListItem(modifier = Modifier.clickable { onCharacterClick(id) }) {
                Text(stringResource(R.string.episode_character, id))
            }
            HorizontalDivider()
        }
    }
}

@Preview
@Composable
private fun EpisodeDetailPreview() {
    val episode = EpisodeItem(1, "Pilot", "02/12/2013", "S01E01")
    RickAndMortyTheme {
        EpisodeDetailScreen(
            EpisodeDetailUiState(episode, listOf(1, 2, 35)),
            onCharacterClick = {},
            onBack = {},
        )
    }
}

@Preview
@Composable
private fun EpisodeDetailNoCharactersPreview() {
    val episode = EpisodeItem(1, "Pilot", "02/12/2013", "S01E01")
    RickAndMortyTheme {
        EpisodeDetailScreen(EpisodeDetailUiState(episode), onCharacterClick = {}, onBack = {})
    }
}

@Preview
@Composable
private fun EpisodeDetailNotFoundPreview() {
    RickAndMortyTheme {
        EpisodeDetailScreen(EpisodeDetailUiState(), onCharacterClick = {}, onBack = {})
    }
}
