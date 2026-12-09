package me.manulorenzo.rickandmorty.episodes

import java.time.Duration
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class RefreshedAgoTest {
    private val lastRefreshed = Instant.parse("2026-12-07T12:00:00Z")

    private fun after(elapsed: Duration) =
        refreshedAgo(lastRefreshed, now = lastRefreshed + elapsed)

    @Test
    fun `is just now for the first minute`() {
        assertEquals(RefreshedAgo.JustNow, after(Duration.ZERO))
        assertEquals(RefreshedAgo.JustNow, after(Duration.ofSeconds(59)))
    }

    @Test
    fun `counts minutes for the first hour`() {
        assertEquals(RefreshedAgo.Minutes(1), after(Duration.ofMinutes(1)))
        assertEquals(RefreshedAgo.Minutes(59), after(Duration.ofMinutes(59)))
    }

    @Test
    fun `counts hours for the first day`() {
        assertEquals(RefreshedAgo.Hours(1), after(Duration.ofHours(1)))
        assertEquals(RefreshedAgo.Hours(23), after(Duration.ofHours(23)))
    }

    @Test
    fun `counts days after that`() {
        assertEquals(RefreshedAgo.Days(1), after(Duration.ofDays(1)))
        assertEquals(RefreshedAgo.Days(40), after(Duration.ofDays(40)))
    }

    @Test
    fun `is just now when the refresh time is in the future`() {
        assertEquals(RefreshedAgo.JustNow, after(Duration.ofHours(-3)))
    }
}
