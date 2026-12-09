package me.manulorenzo.rickandmorty.domain.model

sealed interface RefreshResult {
    data object Success : RefreshResult
}

sealed interface RefreshError : RefreshResult {
    /** The server could not be reached. */
    data object Network : RefreshError

    /** The server answered with an error. */
    data object Server : RefreshError

    /** The server doesn't know what was asked for, so trying again won't help. */
    data object NotFound : RefreshError

    data class Unknown(val cause: Throwable) : RefreshError
}
