package me.manulorenzo.rickandmorty.data.network

import java.time.LocalDate
import me.manulorenzo.rickandmorty.data.database.EpisodeEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EpisodeDtoTest {
    private val dto = EpisodeDto(
        id = 1,
        name = "Pilot",
        airDate = "December 2, 2013",
        code = "S01E01",
        characterUrls = listOf(
            "https://rickandmortyapi.com/api/character/1",
            "https://rickandmortyapi.com/api/character/35",
        ),
    )

    @Test
    fun `maps every field`() {
        val expected = EpisodeEntity(
            id = 1,
            name = "Pilot",
            airDate = LocalDate.of(2013, 12, 2),
            code = "S01E01",
            characterIds = listOf(1, 35),
        )

        assertEquals(expected, dto.toEntity())
    }

    @Test
    fun `unexpected air date becomes null`() {
        assertNull(dto.copy(airDate = "2013-12-02").toEntity().airDate)
        assertNull(dto.copy(airDate = "").toEntity().airDate)
        assertNull(dto.copy(airDate = null).toEntity().airDate)
    }

    @Test
    fun `malformed character URLs are skipped`() {
        val urls =
            listOf("https://rickandmortyapi.com/api/character/", "not a url", ".../character/7")

        assertEquals(listOf(7), dto.copy(characterUrls = urls).toEntity().characterIds)
    }
}
