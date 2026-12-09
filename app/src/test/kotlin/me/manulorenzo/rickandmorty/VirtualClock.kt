package me.manulorenzo.rickandmorty

import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import kotlinx.coroutines.test.TestCoroutineScheduler

/**
 * A clock that reads the coroutine test's virtual time, which starts at Instant.EPOCH.
 * A delay of a minute in the test moves this clock a minute too, so a test has one clock to move, not two.
 */
class VirtualClock(private val scheduler: TestCoroutineScheduler) : Clock() {
    override fun instant(): Instant = Instant.ofEpochMilli(scheduler.currentTime)

    override fun getZone(): ZoneId = ZoneOffset.UTC

    override fun withZone(zone: ZoneId): Clock = this
}
