package dev.luisamartins.focus.feature008.test

import dev.luisamartins.focus.feature008.api.Feature008Api
import dev.luisamartins.focus.feature008.impl.Feature008Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature008Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-008", Feature008Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature008Impl.run().startsWith(Feature008Fixtures.EXPECTED_PREFIX), Feature008Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature008Impl.run().contains("|impl@"), Feature008Impl.run())
    }
}
