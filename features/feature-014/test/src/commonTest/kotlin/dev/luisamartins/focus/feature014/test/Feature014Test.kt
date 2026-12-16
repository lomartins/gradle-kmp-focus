package dev.luisamartins.focus.feature014.test

import dev.luisamartins.focus.feature014.api.Feature014Api
import dev.luisamartins.focus.feature014.impl.Feature014Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature014Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-014", Feature014Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature014Impl.run().startsWith(Feature014Fixtures.EXPECTED_PREFIX), Feature014Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature014Impl.run().contains("|impl@"), Feature014Impl.run())
    }
}
