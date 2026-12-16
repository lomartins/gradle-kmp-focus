package dev.luisamartins.focus.feature100.test

import dev.luisamartins.focus.feature100.api.Feature100Api
import dev.luisamartins.focus.feature100.impl.Feature100Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature100Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-100", Feature100Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature100Impl.run().startsWith(Feature100Fixtures.EXPECTED_PREFIX), Feature100Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature100Impl.run().contains("|impl@"), Feature100Impl.run())
    }
}
