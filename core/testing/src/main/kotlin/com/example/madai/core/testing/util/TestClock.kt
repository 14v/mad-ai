package com.example.madai.core.testing.util

import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

/** Test only. [Clock] that only moves when told to. */
class TestClock(var now: Instant = Instant.fromEpochSeconds(1_800_000_000)) : Clock {
    override fun now(): Instant = now

    fun advanceBy(duration: Duration) {
        now += duration
    }
}
