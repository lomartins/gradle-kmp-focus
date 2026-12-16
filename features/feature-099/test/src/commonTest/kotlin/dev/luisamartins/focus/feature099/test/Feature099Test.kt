package dev.luisamartins.focus.feature099.test

import dev.luisamartins.focus.feature099.api.Feature099Api
import dev.luisamartins.focus.feature099.impl.Feature099Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature099Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-099", Feature099Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature099Impl.run().startsWith(Feature099Fixtures.EXPECTED_PREFIX), Feature099Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature099Impl.run().contains("|impl@"), Feature099Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature099Impl.run().contains("feature-055:api@"), Feature099Impl.run())
    }
}
