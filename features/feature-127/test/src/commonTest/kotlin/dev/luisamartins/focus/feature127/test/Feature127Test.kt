package dev.luisamartins.focus.feature127.test

import dev.luisamartins.focus.feature127.api.Feature127Api
import dev.luisamartins.focus.feature127.impl.Feature127Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature127Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-127", Feature127Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature127Impl.run().startsWith(Feature127Fixtures.EXPECTED_PREFIX), Feature127Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature127Impl.run().contains("|impl@"), Feature127Impl.run())
    }
}
