package dev.luisamartins.focus.feature054.test

import dev.luisamartins.focus.feature054.api.Feature054Api
import dev.luisamartins.focus.feature054.impl.Feature054Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature054Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-054", Feature054Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature054Impl.run().startsWith(Feature054Fixtures.EXPECTED_PREFIX), Feature054Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature054Impl.run().contains("|impl@"), Feature054Impl.run())
    }
}
