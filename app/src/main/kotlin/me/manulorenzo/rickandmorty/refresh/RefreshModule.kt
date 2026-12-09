package me.manulorenzo.rickandmorty.refresh

import org.koin.androidx.workmanager.dsl.workerOf
import org.koin.dsl.module

val refreshModule = module {
    workerOf(::RefreshEpisodesWorker)
}
