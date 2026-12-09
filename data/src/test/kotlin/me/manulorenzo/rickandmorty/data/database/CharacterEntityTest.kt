package me.manulorenzo.rickandmorty.data.database

import me.manulorenzo.rickandmorty.domain.model.CharacterStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class CharacterEntityTest {
    @Test
    fun `maps status regardless of case`() {
        assertEquals(CharacterStatus.DEAD, statusOf("Dead"))
        assertEquals(CharacterStatus.ALIVE, statusOf("ALIVE"))
        assertEquals(CharacterStatus.UNKNOWN, statusOf("unknown"))
    }

    @Test
    fun `unexpected status becomes unknown`() {
        assertEquals(CharacterStatus.UNKNOWN, statusOf("Zombie"))
        assertEquals(CharacterStatus.UNKNOWN, statusOf(""))
    }

    private fun statusOf(status: String) = CharacterEntity(
        id = 1,
        name = "Rick Sanchez",
        status = status,
        species = "Human",
        originName = "Earth (C-137)",
        imageUrl = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
        episodeCount = 51,
    ).toDomain().status
}
