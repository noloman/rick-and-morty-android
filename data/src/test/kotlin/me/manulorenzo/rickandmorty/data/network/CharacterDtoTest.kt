package me.manulorenzo.rickandmorty.data.network

import me.manulorenzo.rickandmorty.data.database.CharacterEntity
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
        val expected = CharacterEntity(
            id = 1,
            name = "Rick Sanchez",
            status = "Alive",
            species = "Human",
            originName = "Earth (C-137)",
            imageUrl = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
            episodeCount = 2,
        )

        assertEquals(expected, dto.toEntity())
    }
}
