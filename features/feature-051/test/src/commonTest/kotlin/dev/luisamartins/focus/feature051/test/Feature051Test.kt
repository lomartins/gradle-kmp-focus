package dev.luisamartins.focus.feature051.test

import dev.luisamartins.focus.feature051.api.Feature051Api
import dev.luisamartins.focus.feature051.impl.Feature051Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature051Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-051", Feature051Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature051Impl.run().startsWith(Feature051Fixtures.EXPECTED_PREFIX), Feature051Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature051Impl.run().contains("|impl@"), Feature051Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature051Impl.run().contains("feature-029:api@"), Feature051Impl.run())
    }
}
