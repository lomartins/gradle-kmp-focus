package dev.luisamartins.focus.feature067.test

import dev.luisamartins.focus.feature067.api.Feature067Api
import dev.luisamartins.focus.feature067.impl.Feature067Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature067Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-067", Feature067Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature067Impl.run().startsWith(Feature067Fixtures.EXPECTED_PREFIX), Feature067Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature067Impl.run().contains("|impl@"), Feature067Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature067Impl.run().contains("feature-005:api@"), Feature067Impl.run())
    }
}
