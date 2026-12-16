package dev.luisamartins.focus.feature020.test

import dev.luisamartins.focus.feature020.api.Feature020Api
import dev.luisamartins.focus.feature020.impl.Feature020Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature020Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-020", Feature020Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature020Impl.run().startsWith(Feature020Fixtures.EXPECTED_PREFIX), Feature020Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature020Impl.run().contains("|impl@"), Feature020Impl.run())
    }
}
