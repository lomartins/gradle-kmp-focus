package dev.luisamartins.focus.feature019.test

import dev.luisamartins.focus.feature019.api.Feature019Api
import dev.luisamartins.focus.feature019.impl.Feature019Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature019Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-019", Feature019Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature019Impl.run().startsWith(Feature019Fixtures.EXPECTED_PREFIX), Feature019Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature019Impl.run().contains("|impl@"), Feature019Impl.run())
    }
}
