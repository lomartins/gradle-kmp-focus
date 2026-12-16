package dev.luisamartins.focus.feature080.test

import dev.luisamartins.focus.feature080.api.Feature080Api
import dev.luisamartins.focus.feature080.impl.Feature080Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature080Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-080", Feature080Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature080Impl.run().startsWith(Feature080Fixtures.EXPECTED_PREFIX), Feature080Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature080Impl.run().contains("|impl@"), Feature080Impl.run())
    }
}
