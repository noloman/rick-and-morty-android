package com.luscii.rickandmorty.di

import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.verify.verify

class KoinModulesTest {
    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun `every dependency in the graph can be resolved`() {
        appModule.verify()
    }
}
