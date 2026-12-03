package com.luscii.rickandmorty.data.network

import com.luscii.rickandmorty.domain.model.Character
import com.luscii.rickandmorty.domain.model.CharacterStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class CharacterDtoTest {
    private val dto = CharacterDto(
        id = 1,
        name = "Rick Sanchez",
        status = "Alive",
        species = "Human",
        origin = OriginDto(name = "Earth (C-137)"),
        imageUrl = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
        episodeUrls = listOf(
            "https://rickandmortyapi.com/api/episode/1",
            "https://rickandmortyapi.com/api/episode/2",
        ),
    )

    @Test
    fun `maps every field`() {
        val expected = Character(
            id = 1,
            name = "Rick Sanchez",
            status = CharacterStatus.ALIVE,
            species = "Human",
            originName = "Earth (C-137)",
            imageUrl = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
            episodeCount = 2,
        )

        assertEquals(expected, dto.toDomain())
    }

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

    private fun statusOf(status: String) = dto.copy(status = status).toDomain().status
}
