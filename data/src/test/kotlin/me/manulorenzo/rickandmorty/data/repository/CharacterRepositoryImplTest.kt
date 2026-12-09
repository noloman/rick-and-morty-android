package me.manulorenzo.rickandmorty.data.repository

import java.io.IOException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import me.manulorenzo.rickandmorty.data.network.CharacterDto
import me.manulorenzo.rickandmorty.data.network.OriginDto
import me.manulorenzo.rickandmorty.domain.model.Character
import me.manulorenzo.rickandmorty.domain.model.CharacterStatus
import me.manulorenzo.rickandmorty.domain.model.RefreshError
import me.manulorenzo.rickandmorty.domain.model.RefreshResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CharacterRepositoryImplTest {
    private val api = FakeRickAndMortyApi()
    private val repository = CharacterRepositoryImpl(api, FakeCharacterDao())

    @Test
    fun `refresh stores only that character`() = runTest {
        api.character = ::character

        assertEquals(RefreshResult.Success, repository.refreshCharacter(1))

        val rick = Character(
            id = 1,
            name = "Character 1",
            status = CharacterStatus.ALIVE,
            species = "Human",
            originName = "Earth (C-137)",
            imageUrl = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
            episodeCount = 1,
        )
        assertEquals(rick, repository.observeCharacter(1).first())
        assertNull(repository.observeCharacter(2).first())
    }

    @Test
    fun `failed refresh keeps the stored character`() = runTest {
        api.character = ::character
        repository.refreshCharacter(1)

        api.character = { throw IOException() }

        assertEquals(RefreshError.Network, repository.refreshCharacter(1))
        assertEquals("Character 1", repository.observeCharacter(1).first()?.name)
    }

    private fun character(id: Int) = CharacterDto(
        id = id,
        name = "Character $id",
        status = "Alive",
        species = "Human",
        origin = OriginDto(name = "Earth (C-137)"),
        imageUrl = "https://rickandmortyapi.com/api/character/avatar/$id.jpeg",
        episodeUrls = listOf("https://rickandmortyapi.com/api/episode/1"),
    )
}
