package com.luscii.rickandmorty.data.di

import com.luscii.rickandmorty.data.network.createRickAndMortyApi
import org.koin.dsl.module

internal val networkModule = module {
    single { createRickAndMortyApi(baseUrl = "https://rickandmortyapi.com/api/") }
}
