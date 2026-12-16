package dev.luisamartins.focus.feature120.test

import dev.luisamartins.focus.feature120.api.Feature120Api
import dev.luisamartins.focus.feature120.impl.Feature120Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature120Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-120", Feature120Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature120Impl.run().startsWith(Feature120Fixtures.EXPECTED_PREFIX), Feature120Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature120Impl.run().contains("|impl@"), Feature120Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature120Impl.run().contains("feature-004:api@"), Feature120Impl.run())
    }
}
