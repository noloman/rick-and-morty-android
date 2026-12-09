package me.manulorenzo.rickandmorty.data.database

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CharacterDaoTest {
    private val database = Room.inMemoryDatabaseBuilder(
        InstrumentationRegistry.getInstrumentation().targetContext,
        RickAndMortyDatabase::class.java,
    ).build()
    private val dao = database.characterDao()

    private val rick = CharacterEntity(
        id = 1,
        name = "Rick Sanchez",
        status = "Alive",
        species = "Human",
        originName = "Earth (C-137)",
        imageUrl = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
        episodeCount = 51,
    )

    @After
    fun tearDown() = database.close()

    @Test
    fun upsertReplacesStoredCharacter() = runTest {
        dao.upsert(rick)
        dao.upsert(rick.copy(status = "Dead"))

        assertEquals(rick.copy(status = "Dead"), dao.observe(1).first())
    }

    @Test
    fun characterThatIsNotStoredIsNull() = runTest {
        dao.upsert(rick)

        assertNull(dao.observe(2).first())
    }
}
