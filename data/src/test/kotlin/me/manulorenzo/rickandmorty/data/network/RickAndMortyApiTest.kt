package me.manulorenzo.rickandmorty.data.network

import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException

class RickAndMortyApiTest {
    private val server = MockWebServer()
    private lateinit var api: RickAndMortyApi

    @Before
    fun setUp() {
        server.start()
        api = createRickAndMortyApi(server.url("/api/").toString())
    }

    @After
    fun tearDown() {
        server.close()
    }

    @Test
    fun `reads a page of episodes`() = runTest {
        enqueueFixture("episode_page.json")

        val page = api.getEpisodes(page = 3)

        assertEquals("/api/episode?page=3", server.takeRequest().target)
        assertEquals(3, page.info.pages)
        assertEquals(listOf(50, 51), page.results.map { it.id })
        assertEquals(
            EpisodeDto(
                id = 51,
                name = "Rickmurai Jack",
                airDate = "September 5, 2021",
                code = "S05E10",
                characterUrls = listOf(
                    "https://rickandmortyapi.com/api/character/1",
                    "https://rickandmortyapi.com/api/character/2",
                ),
            ),
            page.results.last(),
        )
    }

    @Test
    fun `reads a character`() = runTest {
        enqueueFixture("character.json")

        val character = api.getCharacter(id = 1)

        assertEquals("/api/character/1", server.takeRequest().target)
        assertEquals(
            CharacterDto(
                id = 1,
                name = "Rick Sanchez",
                status = "Alive",
                species = "Human",
                origin = OriginDto(name = "Earth (C-137)"),
                imageUrl = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
                episodeUrls = listOf(
                    "https://rickandmortyapi.com/api/episode/1",
                    "https://rickandmortyapi.com/api/episode/2",
                    "https://rickandmortyapi.com/api/episode/3",
                ),
            ),
            character,
        )
    }

    @Test
    fun `episode with a null or missing air date still decodes`() = runTest {
        server.enqueue(
            MockResponse(
                body = """
                {"info": {"pages": 1}, "results": [
                  {"id": 1, "name": "Pilot", "air_date": null, "episode": "S01E01", "characters": []},
                  {"id": 2, "name": "Lawnmower Dog", "episode": "S01E02", "characters": []}
                ]}
                """,
            ),
        )

        val page = api.getEpisodes(page = 1)

        assertEquals(listOf(null, null), page.results.map { it.airDate })
    }

    @Test
    fun `character with null or missing details gets the API's own unknown`() = runTest {
        server.enqueue(
            MockResponse(
                body = """
                {"id": 1, "name": "Rick Sanchez", "status": null, "image": null, "episode": []}
                """,
            ),
        )

        val character = api.getCharacter(id = 1)

        assertEquals(
            CharacterDto(
                id = 1,
                name = "Rick Sanchez",
                status = "unknown",
                species = "unknown",
                origin = OriginDto(name = "unknown"),
                imageUrl = "",
                episodeUrls = emptyList(),
            ),
            character,
        )
    }

    @Test
    fun `character with a null origin or origin name gets the API's own unknown`() = runTest {
        server.enqueue(
            MockResponse(body = """{"id": 1, "name": "Rick", "origin": null, "episode": []}"""),
        )
        server.enqueue(
            MockResponse(
                body = """{"id": 2, "name": "Morty", "origin": {"name": null}, "episode": []}""",
            ),
        )

        val origins = listOf(api.getCharacter(id = 1).origin, api.getCharacter(id = 2).origin)

        assertEquals(listOf(OriginDto(name = "unknown"), OriginDto(name = "unknown")), origins)
    }

    @Test
    fun `server error is thrown`() = runTest {
        server.enqueue(MockResponse(code = 500))

        val error = runCatching { api.getCharacter(id = 1) }.exceptionOrNull()

        assertEquals(500, (error as HttpException).code())
    }

    @Test
    fun `incomplete response is thrown`() = runTest {
        server.enqueue(MockResponse(body = """{"id": 1}"""))

        val error = runCatching { api.getCharacter(id = 1) }.exceptionOrNull()

        assertTrue(error is SerializationException)
    }

    @Test
    fun `stalled response times out as a network error`() = runTest {
        val api =
            createRickAndMortyApi(server.url("/api/").toString(), callTimeout = 200.milliseconds)
        server.enqueue(MockResponse.Builder().headersDelay(5, TimeUnit.SECONDS).build())

        val error = runCatching { api.getCharacter(id = 1) }.exceptionOrNull()

        assertTrue(error is IOException)
    }

    private fun enqueueFixture(name: String) {
        val body = checkNotNull(javaClass.getResource("/$name")).readText()
        server.enqueue(MockResponse(body = body))
    }
}
