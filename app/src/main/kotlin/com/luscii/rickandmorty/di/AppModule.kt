package com.luscii.rickandmorty.di

import com.luscii.rickandmorty.data.di.networkModule
import org.koin.dsl.module

val appModule = module {
    includes(networkModule)
}
