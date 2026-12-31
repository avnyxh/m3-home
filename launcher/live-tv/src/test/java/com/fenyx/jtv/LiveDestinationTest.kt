package com.fenyx.jtv

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveDestinationTest {
    @Test fun eachLauncherEntryResolvesToItsDestination() {
        val expected = mapOf(
            "channels" to LiveDestination.CHANNELS, "guide" to LiveDestination.GUIDE,
            "search" to LiveDestination.SEARCH, "favourites" to LiveDestination.FAVOURITES,
        )
        expected.forEach { (key, destination) -> assertEquals(destination, LiveDestination.from(key)) }
    }

    @Test fun normalLaunchAndStaleEntryFallBackToChannels() {
        for (key in listOf(null, "", "removed-route", "../player")) {
            assertEquals(LiveDestination.CHANNELS, LiveDestination.from(key))
        }
    }

    @Test fun explicitBrowseTasksCannotBeInterruptedByAutoplay() {
        assertTrue(LiveDestination.CHANNELS.allowsAutoplay)
        for (entry in listOf(LiveDestination.GUIDE, LiveDestination.SEARCH, LiveDestination.FAVOURITES)) {
            assertFalse(entry.allowsAutoplay)
        }
    }
}
