package dev.luisamartins.focus.feature048.test

import dev.luisamartins.focus.feature048.api.Feature048Api
import dev.luisamartins.focus.feature048.impl.Feature048Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature048Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-048", Feature048Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature048Impl.run().startsWith(Feature048Fixtures.EXPECTED_PREFIX), Feature048Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature048Impl.run().contains("|impl@"), Feature048Impl.run())
    }
}
