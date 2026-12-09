package me.manulorenzo.rickandmorty.data.database

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EpisodeDaoTest {
    private val database = Room.inMemoryDatabaseBuilder(
        InstrumentationRegistry.getInstrumentation().targetContext,
        RickAndMortyDatabase::class.java,
    ).build()
    private val dao = database.episodeDao()

    private val pilot = EpisodeEntity(1, "Pilot", LocalDate.of(2013, 12, 2), "S01E01", listOf(1, 2))
    private val lawnmowerDog = EpisodeEntity(2, "Lawnmower Dog", null, "S01E02", emptyList())

    @After
    fun tearDown() = database.close()

    @Test
    fun storesEveryField() = runTest {
        dao.replaceAll(listOf(lawnmowerDog, pilot))

        assertEquals(listOf(pilot, lawnmowerDog), dao.observeAll().first())
        assertEquals(pilot, dao.observe(1).first())
    }

    @Test
    fun replaceAllRemovesEpisodesNoLongerInTheList() = runTest {
        dao.replaceAll(listOf(pilot, lawnmowerDog))
        dao.replaceAll(listOf(lawnmowerDog))

        assertEquals(listOf(lawnmowerDog), dao.observeAll().first())
    }

    @Test
    fun replaceAllKeepsOldEpisodesWhenInsertingFails() = runTest {
        dao.replaceAll(listOf(pilot))

        val result = runCatching { dao.replaceAll(listOf(lawnmowerDog, lawnmowerDog)) }

        assertTrue(result.exceptionOrNull() is SQLiteConstraintException)
        assertEquals(listOf(pilot), dao.observeAll().first())
    }
}
