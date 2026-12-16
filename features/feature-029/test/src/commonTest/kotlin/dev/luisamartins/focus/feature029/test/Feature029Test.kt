package dev.luisamartins.focus.feature029.test

import dev.luisamartins.focus.feature029.api.Feature029Api
import dev.luisamartins.focus.feature029.impl.Feature029Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature029Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-029", Feature029Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature029Impl.run().startsWith(Feature029Fixtures.EXPECTED_PREFIX), Feature029Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature029Impl.run().contains("|impl@"), Feature029Impl.run())
    }
}
