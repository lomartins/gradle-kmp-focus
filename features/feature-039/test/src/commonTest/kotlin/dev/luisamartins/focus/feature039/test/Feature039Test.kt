package dev.luisamartins.focus.feature039.test

import dev.luisamartins.focus.feature039.api.Feature039Api
import dev.luisamartins.focus.feature039.impl.Feature039Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature039Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-039", Feature039Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature039Impl.run().startsWith(Feature039Fixtures.EXPECTED_PREFIX), Feature039Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature039Impl.run().contains("|impl@"), Feature039Impl.run())
    }
}
