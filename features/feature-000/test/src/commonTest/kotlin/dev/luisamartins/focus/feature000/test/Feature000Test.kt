package dev.luisamartins.focus.feature000.test

import dev.luisamartins.focus.feature000.api.Feature000Api
import dev.luisamartins.focus.feature000.impl.Feature000Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature000Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-000", Feature000Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature000Impl.run().startsWith(Feature000Fixtures.EXPECTED_PREFIX), Feature000Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature000Impl.run().contains("|impl@"), Feature000Impl.run())
    }
}
