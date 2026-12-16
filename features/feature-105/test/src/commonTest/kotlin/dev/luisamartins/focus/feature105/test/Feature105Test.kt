package dev.luisamartins.focus.feature105.test

import dev.luisamartins.focus.feature105.api.Feature105Api
import dev.luisamartins.focus.feature105.impl.Feature105Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature105Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-105", Feature105Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature105Impl.run().startsWith(Feature105Fixtures.EXPECTED_PREFIX), Feature105Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature105Impl.run().contains("|impl@"), Feature105Impl.run())
    }
}
