package com.luscii.rickandmorty.data.repository

import kotlin.coroutines.cancellation.CancellationException

/** Like runCatching, but lets cancellation through. */
internal suspend fun resultOf(block: suspend () -> Unit): Result<Unit> =
    try {
        block()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
