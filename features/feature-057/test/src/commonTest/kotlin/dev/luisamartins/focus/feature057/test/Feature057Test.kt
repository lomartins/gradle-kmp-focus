package dev.luisamartins.focus.feature057.test

import dev.luisamartins.focus.feature057.api.Feature057Api
import dev.luisamartins.focus.feature057.impl.Feature057Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature057Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-057", Feature057Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature057Impl.run().startsWith(Feature057Fixtures.EXPECTED_PREFIX), Feature057Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature057Impl.run().contains("|impl@"), Feature057Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature057Impl.run().contains("feature-012:api@"), Feature057Impl.run())
    }
}
