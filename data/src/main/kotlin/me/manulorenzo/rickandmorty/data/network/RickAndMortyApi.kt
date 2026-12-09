package me.manulorenzo.rickandmorty.data.network

import java.util.concurrent.TimeUnit
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

internal interface RickAndMortyApi {
    /** Pages start at 1. */
    @GET("episode")
    suspend fun getEpisodes(@Query("page") page: Int): EpisodePageDto

    @GET("character/{id}")
    suspend fun getCharacter(@Path("id") id: Int): CharacterDto
}

/**
 * [callTimeout] caps a whole request, so a stalled connection turns into a network error
 * instead of a spinner that lasts minutes.
 */
internal fun createRickAndMortyApi(
    baseUrl: String,
    callTimeout: Duration = 15.seconds,
): RickAndMortyApi {
    val json = Json {
        ignoreUnknownKeys = true
        // A null for a field with a default gets the default, like a missing field does.
        coerceInputValues = true
    }
    val client = OkHttpClient.Builder()
        .callTimeout(callTimeout.inWholeMilliseconds, TimeUnit.MILLISECONDS)
        .build()
    return Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create()
}
