package me.manulorenzo.rickandmorty.characters

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import me.manulorenzo.rickandmorty.R
import me.manulorenzo.rickandmorty.domain.export.ExportResult
import me.manulorenzo.rickandmorty.domain.model.Character
import me.manulorenzo.rickandmorty.domain.model.CharacterStatus
import me.manulorenzo.rickandmorty.domain.model.RefreshError
import me.manulorenzo.rickandmorty.ui.Loading
import me.manulorenzo.rickandmorty.ui.RefreshErrorMessage
import me.manulorenzo.rickandmorty.ui.theme.RickAndMortyTheme

@Composable
fun CharacterDetailScreen(onBack: () -> Unit, viewModel: CharacterDetailViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CharacterDetailScreen(uiState = uiState, onAction = viewModel::onAction, onBack = onBack)
}

@Composable
internal fun CharacterDetailScreen(
    uiState: CharacterDetailUiState,
    onAction: (CharacterDetailAction) -> Unit,
    onBack: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val exportedMessage = uiState.character?.let {
        stringResource(R.string.character_exported, it.name)
    }
    val exportFailedMessage = stringResource(R.string.character_export_failed)
    // The effect outlives a recomposition, so it calls the latest onAction, not the first one.
    val currentOnAction by rememberUpdatedState(onAction)
    LaunchedEffect(uiState.exportResult) {
        when (val result = uiState.exportResult) {
            is ExportResult.Saved -> exportedMessage?.let {
                snackbarHostState.showExported(it, result.uri.toUri(), result.fileName)
            }

            ExportResult.Failed -> snackbarHostState.showSnackbar(exportFailedMessage)

            null -> return@LaunchedEffect
        }
        // Only now: clearing the result earlier would restart this effect and close the snackbar.
        currentOnAction(CharacterDetailAction.ExportResultShown)
    }
    Scaffold(
        snackbarHost = { ExportSnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.character_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painterResource(R.drawable.ic_arrow_back),
                            stringResource(R.string.back),
                        )
                    }
                },
                actions = {
                    if (uiState.character != null) {
                        IconButton(onClick = { onAction(CharacterDetailAction.Export) }) {
                            Icon(
                                painterResource(R.drawable.ic_download),
                                stringResource(R.string.character_export),
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        when {
            uiState.character != null -> CharacterDetail(
                uiState.character,
                uiState.error,
                onAction,
                innerPadding,
            )

            uiState.error != null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                RefreshErrorMessage(
                    error = uiState.error,
                    onRetry = { onAction(CharacterDetailAction.Refresh) },
                )
            }

            else -> Loading(
                stringResource(R.string.character_loading),
                Modifier.padding(innerPadding),
            )
        }
    }
}

@Composable
private fun CharacterDetail(
    character: Character,
    error: RefreshError?,
    onAction: (CharacterDetailAction) -> Unit,
    contentPadding: PaddingValues,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (error != null) {
            RefreshErrorMessage(error, onRetry = { onAction(CharacterDetailAction.Refresh) })
        }
        AsyncImage(
            model = character.imageUrl,
            contentDescription = null, // The name is right below.
            modifier = Modifier
                .padding(16.dp)
                .size(200.dp)
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        )
        Text(
            text = character.name,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .semantics { heading() },
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        Detail(stringResource(R.string.character_status), stringResource(character.status.label))
        Detail(stringResource(R.string.character_species), character.species)
        Detail(stringResource(R.string.character_origin), character.originName)
        Detail(stringResource(R.string.character_episode_count), character.episodeCount.toString())
    }
}

@Composable
private fun Detail(label: String, value: String) {
    ListItem(overlineContent = { Text(label) }) { Text(value) }
}

private val CharacterStatus.label: Int
    get() = when (this) {
        CharacterStatus.ALIVE -> R.string.character_status_alive
        CharacterStatus.DEAD -> R.string.character_status_dead
        CharacterStatus.UNKNOWN -> R.string.character_status_unknown
    }

@Preview
@Composable
private fun CharacterDetailPreview() {
    val rick = Character(1, "Rick Sanchez", CharacterStatus.ALIVE, "Human", "Earth (C-137)", "", 51)
    RickAndMortyTheme {
        CharacterDetailScreen(CharacterDetailUiState(rick), onAction = {}, onBack = {})
    }
}

@Preview
@Composable
private fun CharacterDetailErrorPreview() {
    RickAndMortyTheme {
        CharacterDetailScreen(
            CharacterDetailUiState(error = RefreshError.Network),
            onAction = {},
            onBack = {},
        )
    }
}

@Preview
@Composable
private fun CharacterDetailNotFoundPreview() {
    RickAndMortyTheme {
        CharacterDetailScreen(
            CharacterDetailUiState(error = RefreshError.NotFound),
            onAction = {},
            onBack = {},
        )
    }
}

@Preview
@Composable
private fun CharacterDetailLoadingPreview() {
    RickAndMortyTheme {
        CharacterDetailScreen(CharacterDetailUiState(), onAction = {}, onBack = {})
    }
}

@Preview
@Composable
private fun CharacterDetailStoredErrorPreview() {
    val rick = Character(1, "Rick Sanchez", CharacterStatus.ALIVE, "Human", "Earth (C-137)", "", 51)
    RickAndMortyTheme {
        CharacterDetailScreen(
            CharacterDetailUiState(rick, RefreshError.Network),
            onAction = {},
            onBack = {},
        )
    }
}
