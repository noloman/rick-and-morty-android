package com.luscii.rickandmorty.domain.export

import com.luscii.rickandmorty.domain.model.Character
import com.luscii.rickandmorty.domain.model.CharacterStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class CharacterCsvTest {
    private val header = "id,name,status,species,origin,episode_count,image_url\r\n"
    private val rick =
        Character(
            1,
            "Rick Sanchez",
            CharacterStatus.ALIVE,
            "Human",
            "Earth (C-137)",
            "https://img/1.jpeg",
            51,
        )

    @Test
    fun `writes a header and one line per character`() {
        assertEquals(
            header + "1,Rick Sanchez,Alive,Human,Earth (C-137),51,https://img/1.jpeg\r\n",
            CharacterCsv.format(listOf(rick)),
        )
    }

    @Test
    fun `writes an unknown status and a missing picture`() {
        val morty =
            Character(2, "Morty Smith", CharacterStatus.UNKNOWN, "Human", "Earth (C-137)", "", 51)

        assertEquals(
            header + "2,Morty Smith,Unknown,Human,Earth (C-137),51,\r\n",
            CharacterCsv.format(listOf(morty)),
        )
    }

    @Test
    fun `quotes a value with a comma`() {
        val row = CharacterCsv.format(
            listOf(rick.copy(originName = "Earth, Replacement Dimension")),
        )

        assertEquals(
            header +
                "1,Rick Sanchez,Alive,Human,\"Earth, Replacement Dimension\",51,https://img/1.jpeg\r\n",
            row,
        )
    }

    @Test
    fun `doubles quotes inside a quoted value`() {
        val row = CharacterCsv.format(listOf(rick.copy(name = "Rick \"the Smart\"")))

        assertEquals(
            header +
                "1,\"Rick \"\"the Smart\"\"\",Alive,Human,Earth (C-137),51,https://img/1.jpeg\r\n",
            row,
        )
    }

    @Test
    fun `quotes a value with a line break`() {
        val row = CharacterCsv.format(listOf(rick.copy(species = "Human\nRobot")))

        assertEquals(
            header +
                "1,Rick Sanchez,Alive,\"Human\nRobot\",Earth (C-137),51,https://img/1.jpeg\r\n",
            row,
        )
    }

    @Test
    fun `writes only the header for no characters`() {
        assertEquals(header, CharacterCsv.format(emptyList()))
    }

    @Test
    fun `quotes a value with a carriage return`() {
        val row = CharacterCsv.format(listOf(rick.copy(species = "Human\rRobot")))

        assertEquals(
            header +
                "1,Rick Sanchez,Alive,\"Human\rRobot\",Earth (C-137),51,https://img/1.jpeg\r\n",
            row,
        )
    }

    @Test
    fun `keeps a formula from running in a spreadsheet`() {
        val row = CharacterCsv.format(
            listOf(rick.copy(name = "=HYPERLINK(\"x\")", species = "+1", originName = "@SUM(A1)")),
        )

        assertEquals(
            header +
                "1,\"'=HYPERLINK(\"\"x\"\")\",Alive,'+1,'@SUM(A1),51,https://img/1.jpeg\r\n",
            row,
        )
    }

    @Test
    fun `marks a value that starts with a dash or a tab as text`() {
        val row = CharacterCsv.format(listOf(rick.copy(name = "-", species = "\tHuman")))

        assertEquals(
            header + "1,'-,Alive,'\tHuman,Earth (C-137),51,https://img/1.jpeg\r\n",
            row,
        )
    }

    @Test
    fun `leaves a dash inside a value alone`() {
        val row = CharacterCsv.format(listOf(rick.copy(name = "Rick C-137")))

        assertEquals(
            header + "1,Rick C-137,Alive,Human,Earth (C-137),51,https://img/1.jpeg\r\n",
            row,
        )
    }

    @Test
    fun `names the file after the character`() {
        assertEquals("Rick Sanchez.csv", CharacterCsv.fileName(rick))
    }

    @Test
    fun `replaces a slash so the name can't make a folder`() {
        assertEquals("Rick_Morty.csv", CharacterCsv.fileName(rick.copy(name = "Rick/Morty")))
    }

    @Test
    fun `keeps a dot`() {
        assertEquals(
            "Mr. Poopybutthole.csv",
            CharacterCsv.fileName(rick.copy(name = "Mr. Poopybutthole")),
        )
    }

    @Test
    fun `keeps brackets and a dash`() {
        assertEquals("Rick (C-137).csv", CharacterCsv.fileName(rick.copy(name = "Rick (C-137)")))
    }

    @Test
    fun `keeps letters with accents`() {
        assertEquals("Zürich.csv", CharacterCsv.fileName(rick.copy(name = "Zürich")))
    }

    @Test
    fun `uses the id when no letter or digit is left`() {
        assertEquals("character-1.csv", CharacterCsv.fileName(rick.copy(name = "???")))
    }

    @Test
    fun `uses the id for a blank name`() {
        assertEquals("character-1.csv", CharacterCsv.fileName(rick.copy(name = "   ")))
    }

    @Test
    fun `cuts a long name to 100 characters`() {
        assertEquals(
            "a".repeat(100) + ".csv",
            CharacterCsv.fileName(rick.copy(name = "a".repeat(150))),
        )
    }
}
