package me.manulorenzo.rickandmorty.di

import android.content.Context
import androidx.work.WorkerParameters
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.verify.verify

class KoinModulesTest {
    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun `constructor dependencies are declared`() {
        // WorkManager hands the worker its Context and WorkerParameters at run time; Koin doesn't declare them.
        appModule.verify(extraTypes = listOf(Context::class, WorkerParameters::class))
    }
}
