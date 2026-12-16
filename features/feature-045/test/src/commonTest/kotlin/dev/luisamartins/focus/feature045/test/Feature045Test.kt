package dev.luisamartins.focus.feature045.test

import dev.luisamartins.focus.feature045.api.Feature045Api
import dev.luisamartins.focus.feature045.impl.Feature045Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature045Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-045", Feature045Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature045Impl.run().startsWith(Feature045Fixtures.EXPECTED_PREFIX), Feature045Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature045Impl.run().contains("|impl@"), Feature045Impl.run())
    }
}
