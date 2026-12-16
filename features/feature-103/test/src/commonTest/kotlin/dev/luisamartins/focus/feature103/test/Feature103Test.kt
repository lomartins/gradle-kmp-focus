package dev.luisamartins.focus.feature103.test

import dev.luisamartins.focus.feature103.api.Feature103Api
import dev.luisamartins.focus.feature103.impl.Feature103Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature103Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-103", Feature103Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature103Impl.run().startsWith(Feature103Fixtures.EXPECTED_PREFIX), Feature103Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature103Impl.run().contains("|impl@"), Feature103Impl.run())
    }
}
