package dev.luisamartins.focus.feature113.test

import dev.luisamartins.focus.feature113.api.Feature113Api
import dev.luisamartins.focus.feature113.impl.Feature113Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature113Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-113", Feature113Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature113Impl.run().startsWith(Feature113Fixtures.EXPECTED_PREFIX), Feature113Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature113Impl.run().contains("|impl@"), Feature113Impl.run())
    }
}
