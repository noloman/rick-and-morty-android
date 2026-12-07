package com.luscii.rickandmorty.data.repository

import android.database.SQLException
import com.luscii.rickandmorty.domain.model.RefreshError
import com.luscii.rickandmorty.domain.model.RefreshResult
import java.io.IOException
import java.util.logging.Level
import java.util.logging.Logger
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

private val logger = Logger.getLogger("FetchAndSave")

private const val HTTP_NOT_FOUND = 404

/** Turns the expected network and storage exceptions into a [RefreshError]. */
internal suspend fun <T> fetchAndSave(
    fetch: suspend () -> T,
    save: suspend (T) -> Unit,
): RefreshResult {
    val fetched = try {
        fetch()
    } catch (_: IOException) {
        return RefreshError.Network
    } catch (e: HttpException) {
        return if (e.code() == HTTP_NOT_FOUND) RefreshError.NotFound else RefreshError.Server
    } catch (e: SerializationException) {
        return unknownError(e)
    }

    return try {
        save(fetched)
        RefreshResult.Success
    } catch (e: IOException) {
        unknownError(e)
    } catch (e: SQLException) {
        unknownError(e)
    }
}

private fun unknownError(cause: Exception): RefreshError {
    logger.log(Level.WARNING, "Refresh failed", cause)
    return RefreshError.Unknown(cause)
}
