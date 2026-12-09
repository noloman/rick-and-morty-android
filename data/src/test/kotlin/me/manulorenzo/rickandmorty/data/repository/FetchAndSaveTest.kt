package me.manulorenzo.rickandmorty.data.repository

import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import me.manulorenzo.rickandmorty.domain.model.RefreshError
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class FetchAndSaveTest {
    @Test
    fun `maps exceptions while fetching`() = runTest {
        val notFound = HttpException(Response.error<Unit>(404, "".toResponseBody()))
        val serverError = HttpException(Response.error<Unit>(500, "".toResponseBody()))
        val invalidJson = SerializationException()

        assertEquals(RefreshError.Network, fetchFailingWith(IOException()))
        assertEquals(RefreshError.NotFound, fetchFailingWith(notFound))
        assertEquals(RefreshError.Server, fetchFailingWith(serverError))
        assertEquals(RefreshError.Unknown(invalidJson), fetchFailingWith(invalidJson))
    }

    @Test
    fun `cancellation is not turned into an error`() = runTest {
        val error = runCatching { fetchFailingWith(CancellationException()) }.exceptionOrNull()

        assertTrue(error is CancellationException)
    }

    private suspend fun fetchFailingWith(error: Exception) = fetchAndSave(
        fetch = { throw error },
        save = {},
    )
}
