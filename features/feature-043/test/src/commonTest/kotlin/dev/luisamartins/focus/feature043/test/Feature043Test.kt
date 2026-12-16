package dev.luisamartins.focus.feature043.test

import dev.luisamartins.focus.feature043.api.Feature043Api
import dev.luisamartins.focus.feature043.impl.Feature043Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature043Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-043", Feature043Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature043Impl.run().startsWith(Feature043Fixtures.EXPECTED_PREFIX), Feature043Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature043Impl.run().contains("|impl@"), Feature043Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature043Impl.run().contains("feature-029:api@"), Feature043Impl.run())
    }
}
