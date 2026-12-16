package dev.luisamartins.focus.feature030.test

import dev.luisamartins.focus.feature030.api.Feature030Api
import dev.luisamartins.focus.feature030.impl.Feature030Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature030Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-030", Feature030Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature030Impl.run().startsWith(Feature030Fixtures.EXPECTED_PREFIX), Feature030Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature030Impl.run().contains("|impl@"), Feature030Impl.run())
    }
}
