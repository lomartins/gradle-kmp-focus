package dev.luisamartins.focus.feature012.test

import dev.luisamartins.focus.feature012.api.Feature012Api
import dev.luisamartins.focus.feature012.impl.Feature012Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature012Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-012", Feature012Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature012Impl.run().startsWith(Feature012Fixtures.EXPECTED_PREFIX), Feature012Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature012Impl.run().contains("|impl@"), Feature012Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature012Impl.run().contains("feature-003:api@"), Feature012Impl.run())
    }
}
