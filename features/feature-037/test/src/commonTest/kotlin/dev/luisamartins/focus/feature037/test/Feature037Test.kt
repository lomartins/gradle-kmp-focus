package dev.luisamartins.focus.feature037.test

import dev.luisamartins.focus.feature037.api.Feature037Api
import dev.luisamartins.focus.feature037.impl.Feature037Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature037Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-037", Feature037Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature037Impl.run().startsWith(Feature037Fixtures.EXPECTED_PREFIX), Feature037Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature037Impl.run().contains("|impl@"), Feature037Impl.run())
    }
}
