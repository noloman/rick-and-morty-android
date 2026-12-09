package me.manulorenzo.rickandmorty.data.di

import me.manulorenzo.rickandmorty.data.network.createRickAndMortyApi
import org.koin.dsl.module

internal val networkModule = module {
    single { createRickAndMortyApi(baseUrl = "https://rickandmortyapi.com/api/") }
}
