package dev.luisamartins.focus.feature017.test

import dev.luisamartins.focus.feature017.api.Feature017Api
import dev.luisamartins.focus.feature017.impl.Feature017Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature017Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-017", Feature017Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature017Impl.run().startsWith(Feature017Fixtures.EXPECTED_PREFIX), Feature017Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature017Impl.run().contains("|impl@"), Feature017Impl.run())
    }
}
