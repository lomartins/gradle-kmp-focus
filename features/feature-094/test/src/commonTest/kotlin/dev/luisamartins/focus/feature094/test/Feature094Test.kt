package dev.luisamartins.focus.feature094.test

import dev.luisamartins.focus.feature094.api.Feature094Api
import dev.luisamartins.focus.feature094.impl.Feature094Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature094Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-094", Feature094Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature094Impl.run().startsWith(Feature094Fixtures.EXPECTED_PREFIX), Feature094Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature094Impl.run().contains("|impl@"), Feature094Impl.run())
    }
}
