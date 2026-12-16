package dev.luisamartins.focus.feature106.test

import dev.luisamartins.focus.feature106.api.Feature106Api
import dev.luisamartins.focus.feature106.impl.Feature106Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature106Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-106", Feature106Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature106Impl.run().startsWith(Feature106Fixtures.EXPECTED_PREFIX), Feature106Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature106Impl.run().contains("|impl@"), Feature106Impl.run())
    }
}
