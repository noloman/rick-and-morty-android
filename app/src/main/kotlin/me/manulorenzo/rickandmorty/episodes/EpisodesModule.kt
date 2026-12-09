package me.manulorenzo.rickandmorty.episodes

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val episodesModule = module {
    viewModel { EpisodeListViewModel(get(), get()) }
    viewModel { (episodeId: Int) -> EpisodeDetailViewModel(episodeId, get()) }
}
