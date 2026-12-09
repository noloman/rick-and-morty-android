package me.manulorenzo.rickandmorty.episodes

import java.time.LocalDate
import me.manulorenzo.rickandmorty.domain.model.Episode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EpisodeItemTest {
    private val pilot = Episode(
        id = 1,
        name = "Pilot",
        airDate = LocalDate.of(2013, 12, 2),
        code = "S01E01",
        characterIds = listOf(1, 2),
    )

    @Test
    fun `formats the air date as day, month and year`() {
        assertEquals(EpisodeItem(1, "Pilot", "02/12/2013", "S01E01"), pilot.toItem())
    }

    @Test
    fun `has no air date when it is unknown`() {
        assertNull(pilot.copy(airDate = null).toItem().airDate)
    }
}
