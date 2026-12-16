package dev.luisamartins.focus.feature092.test

import dev.luisamartins.focus.feature092.api.Feature092Api
import dev.luisamartins.focus.feature092.impl.Feature092Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature092Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-092", Feature092Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature092Impl.run().startsWith(Feature092Fixtures.EXPECTED_PREFIX), Feature092Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature092Impl.run().contains("|impl@"), Feature092Impl.run())
    }
}
