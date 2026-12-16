package dev.luisamartins.focus.feature004.test

import dev.luisamartins.focus.feature004.api.Feature004Api
import dev.luisamartins.focus.feature004.impl.Feature004Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature004Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-004", Feature004Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature004Impl.run().startsWith(Feature004Fixtures.EXPECTED_PREFIX), Feature004Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature004Impl.run().contains("|impl@"), Feature004Impl.run())
    }
}
