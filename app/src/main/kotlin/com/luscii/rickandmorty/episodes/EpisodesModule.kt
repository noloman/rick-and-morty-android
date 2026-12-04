package com.luscii.rickandmorty.episodes

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val episodesModule = module {
    viewModel { EpisodeListViewModel(get()) }
}
