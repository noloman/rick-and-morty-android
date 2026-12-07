package com.luscii.rickandmorty.refresh

import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.ListenableWorker.Result
import androidx.work.testing.TestListenableWorkerBuilder
import com.luscii.rickandmorty.domain.model.RefreshError
import com.luscii.rickandmorty.domain.model.RefreshResult
import com.luscii.rickandmorty.domain.repository.EpisodeRepository
import com.luscii.rickandmorty.domain.repository.FakeEpisodeRepository
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.koin.androidx.workmanager.factory.KoinWorkerFactory
import org.koin.core.context.loadKoinModules
import org.koin.core.context.unloadKoinModules
import org.koin.dsl.module

class RefreshEpisodesWorkerTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val repository = FakeEpisodeRepository()

    // The app has already started Koin; this swaps in the fake repository for one test.
    private val fakeRepositoryModule = module {
        single<EpisodeRepository> { repository }
    }

    @Before
    fun setUp() = loadKoinModules(fakeRepositoryModule)

    // This also drops the real repository from Koin, which is fine: the test process ends after the run.
    @After
    fun tearDown() = unloadKoinModules(fakeRepositoryModule)

    private suspend fun runWorker(): Result =
        TestListenableWorkerBuilder<RefreshEpisodesWorker>(context)
            .setWorkerFactory(KoinWorkerFactory())
            .build()
            .doWork()

    @Test
    fun succeedsWhenTheRefreshSucceeds() = runTest {
        repository.refreshResult = RefreshResult.Success

        assertEquals(Result.success(), runWorker())
    }

    @Test
    fun retriesWithoutAConnection() = runTest {
        repository.refreshResult = RefreshError.Network

        assertEquals(Result.retry(), runWorker())
    }

    @Test
    fun retriesOnAServerError() = runTest {
        repository.refreshResult = RefreshError.Server

        assertEquals(Result.retry(), runWorker())
    }

    @Test
    fun failsOnAnUnknownError() = runTest {
        repository.refreshResult = RefreshError.Unknown(IllegalStateException("unexpected"))

        assertEquals(Result.failure(), runWorker())
    }
}
