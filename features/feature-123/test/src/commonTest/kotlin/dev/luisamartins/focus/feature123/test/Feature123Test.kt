package dev.luisamartins.focus.feature123.test

import dev.luisamartins.focus.feature123.api.Feature123Api
import dev.luisamartins.focus.feature123.impl.Feature123Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature123Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-123", Feature123Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature123Impl.run().startsWith(Feature123Fixtures.EXPECTED_PREFIX), Feature123Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature123Impl.run().contains("|impl@"), Feature123Impl.run())
    }
}
