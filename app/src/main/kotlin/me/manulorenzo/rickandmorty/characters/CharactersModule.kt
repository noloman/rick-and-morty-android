package me.manulorenzo.rickandmorty.characters

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val charactersModule = module {
    viewModel { (characterId: Int) -> CharacterDetailViewModel(characterId, get(), get()) }
}
