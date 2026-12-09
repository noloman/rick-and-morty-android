package me.manulorenzo.rickandmorty.characters

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Serializable
data class CharacterDetailKey(val characterId: Int) : NavKey

fun EntryProviderScope<NavKey>.charactersEntries(backStack: MutableList<NavKey>) {
    entry<CharacterDetailKey> { key ->
        CharacterDetailScreen(
            onBack = { backStack.remove(key) },
            viewModel = koinViewModel { parametersOf(key.characterId) },
        )
    }
}
