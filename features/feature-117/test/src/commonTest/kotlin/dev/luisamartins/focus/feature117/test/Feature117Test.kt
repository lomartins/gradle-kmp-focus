package dev.luisamartins.focus.feature117.test

import dev.luisamartins.focus.feature117.api.Feature117Api
import dev.luisamartins.focus.feature117.impl.Feature117Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature117Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-117", Feature117Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature117Impl.run().startsWith(Feature117Fixtures.EXPECTED_PREFIX), Feature117Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature117Impl.run().contains("|impl@"), Feature117Impl.run())
    }
}
