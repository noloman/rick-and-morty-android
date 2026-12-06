package com.luscii.rickandmorty.domain.export

import com.luscii.rickandmorty.domain.model.Character
import com.luscii.rickandmorty.domain.model.CharacterStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class CharacterCsvTest {
    private val header = "id,name,status,species,origin,episode_count,image_url\r\n"
    private val rick = Character(1, "Rick Sanchez", CharacterStatus.ALIVE, "Human", "Earth (C-137)", "https://img/1.jpeg", 51)

    @Test
    fun `writes a header and one line per character`() {
        assertEquals(
            header + "1,Rick Sanchez,Alive,Human,Earth (C-137),51,https://img/1.jpeg\r\n",
            CharacterCsv.format(listOf(rick)),
        )
    }

    @Test
    fun `writes an unknown status and a missing picture`() {
        val morty = Character(2, "Morty Smith", CharacterStatus.UNKNOWN, "Human", "Earth (C-137)", "", 51)

        assertEquals(header + "2,Morty Smith,Unknown,Human,Earth (C-137),51,\r\n", CharacterCsv.format(listOf(morty)))
    }

    @Test
    fun `quotes a value with a comma`() {
        val row = CharacterCsv.format(listOf(rick.copy(originName = "Earth, Replacement Dimension")))

        assertEquals(header + "1,Rick Sanchez,Alive,Human,\"Earth, Replacement Dimension\",51,https://img/1.jpeg\r\n", row)
    }

    @Test
    fun `doubles quotes inside a quoted value`() {
        val row = CharacterCsv.format(listOf(rick.copy(name = "Rick \"the Smart\"")))

        assertEquals(header + "1,\"Rick \"\"the Smart\"\"\",Alive,Human,Earth (C-137),51,https://img/1.jpeg\r\n", row)
    }

    @Test
    fun `quotes a value with a line break`() {
        val row = CharacterCsv.format(listOf(rick.copy(species = "Human\nRobot")))

        assertEquals(header + "1,Rick Sanchez,Alive,\"Human\nRobot\",Earth (C-137),51,https://img/1.jpeg\r\n", row)
    }
}
