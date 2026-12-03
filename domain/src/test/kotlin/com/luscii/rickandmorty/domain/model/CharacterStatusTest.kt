package com.luscii.rickandmorty.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class CharacterStatusTest {
    @Test
    fun `maps the values the API sends`() {
        assertEquals(CharacterStatus.ALIVE, CharacterStatus.from("Alive"))
        assertEquals(CharacterStatus.DEAD, CharacterStatus.from("Dead"))
        assertEquals(CharacterStatus.UNKNOWN, CharacterStatus.from("unknown"))
    }

    @Test
    fun `falls back to unknown for anything else`() {
        assertEquals(CharacterStatus.UNKNOWN, CharacterStatus.from("Zombie"))
        assertEquals(CharacterStatus.UNKNOWN, CharacterStatus.from(""))
    }
}
