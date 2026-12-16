package dev.luisamartins.focus.feature068.test

import dev.luisamartins.focus.feature068.api.Feature068Api
import dev.luisamartins.focus.feature068.impl.Feature068Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature068Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-068", Feature068Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature068Impl.run().startsWith(Feature068Fixtures.EXPECTED_PREFIX), Feature068Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature068Impl.run().contains("|impl@"), Feature068Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature068Impl.run().contains("feature-001:api@"), Feature068Impl.run())
    }
}
