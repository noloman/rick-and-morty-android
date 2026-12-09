package me.manulorenzo.rickandmorty.episodes

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable
import me.manulorenzo.rickandmorty.characters.CharacterDetailKey
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Serializable
data object EpisodeListKey : NavKey

@Serializable
data class EpisodeDetailKey(val episodeId: Int) : NavKey

fun EntryProviderScope<NavKey>.episodesEntries(backStack: MutableList<NavKey>) {
    entry<EpisodeListKey> {
        EpisodeListScreen(
            onEpisodeClick = { episodeId ->
                // A quick second tap must not open another episode on top.
                if (backStack.last() == EpisodeListKey) backStack.add(EpisodeDetailKey(episodeId))
            },
        )
    }
    entry<EpisodeDetailKey> { key ->
        EpisodeDetailScreen(
            onCharacterClick = { characterId ->
                if (backStack.last() == key) backStack.add(CharacterDetailKey(characterId))
            },
            onBack = { backStack.remove(key) },
            viewModel = koinViewModel { parametersOf(key.episodeId) },
        )
    }
}
