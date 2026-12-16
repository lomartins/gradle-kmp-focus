package dev.luisamartins.focus.feature119.test

import dev.luisamartins.focus.feature119.api.Feature119Api
import dev.luisamartins.focus.feature119.impl.Feature119Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature119Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-119", Feature119Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature119Impl.run().startsWith(Feature119Fixtures.EXPECTED_PREFIX), Feature119Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature119Impl.run().contains("|impl@"), Feature119Impl.run())
    }
}
