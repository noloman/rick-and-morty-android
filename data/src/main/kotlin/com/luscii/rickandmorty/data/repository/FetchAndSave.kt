package com.luscii.rickandmorty.data.repository

import android.database.SQLException
import com.luscii.rickandmorty.domain.model.RefreshError
import com.luscii.rickandmorty.domain.model.RefreshResult
import java.io.IOException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

/** Turns the expected network and storage exceptions into a [RefreshError]. */
internal suspend fun <T> fetchAndSave(fetch: suspend () -> T, save: suspend (T) -> Unit): RefreshResult {
    val fetched = try {
        fetch()
    } catch (_: IOException) {
        return RefreshError.Network
    } catch (_: HttpException) {
        return RefreshError.Server
    } catch (e: SerializationException) {
        return RefreshError.Unknown(e)
    }

    return try {
        save(fetched)
        RefreshResult.Success
    } catch (e: IOException) {
        RefreshError.Unknown(e)
    } catch (e: SQLException) {
        RefreshError.Unknown(e)
    }
}
