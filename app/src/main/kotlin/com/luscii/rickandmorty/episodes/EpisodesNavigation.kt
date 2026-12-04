package com.luscii.rickandmorty.episodes

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object EpisodeListKey : NavKey

fun EntryProviderScope<NavKey>.episodesEntries() {
    entry<EpisodeListKey> {
        EpisodeListScreen()
    }
}
