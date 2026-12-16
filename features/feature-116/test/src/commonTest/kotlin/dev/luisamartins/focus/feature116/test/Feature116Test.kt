package dev.luisamartins.focus.feature116.test

import dev.luisamartins.focus.feature116.api.Feature116Api
import dev.luisamartins.focus.feature116.impl.Feature116Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature116Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-116", Feature116Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature116Impl.run().startsWith(Feature116Fixtures.EXPECTED_PREFIX), Feature116Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature116Impl.run().contains("|impl@"), Feature116Impl.run())
    }
}
