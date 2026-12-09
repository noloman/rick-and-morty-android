package me.manulorenzo.rickandmorty.episodes

import java.time.Duration
import java.time.Instant

/** How long ago the episodes were last updated, in the largest whole unit. */
sealed interface RefreshedAgo {
    data object JustNow : RefreshedAgo

    data class Minutes(val count: Int) : RefreshedAgo

    data class Hours(val count: Int) : RefreshedAgo

    data class Days(val count: Int) : RefreshedAgo
}

fun refreshedAgo(lastRefreshed: Instant, now: Instant): RefreshedAgo {
    val elapsed = Duration.between(lastRefreshed, now)
    return when {
        // A time in the future (the phone's clock was changed) also counts as just now.
        elapsed.toMinutes() < 1 -> RefreshedAgo.JustNow

        elapsed.toHours() < 1 -> RefreshedAgo.Minutes(elapsed.toMinutes().toInt())

        elapsed.toDays() < 1 -> RefreshedAgo.Hours(elapsed.toHours().toInt())

        else -> RefreshedAgo.Days(elapsed.toDays().toInt())
    }
}
