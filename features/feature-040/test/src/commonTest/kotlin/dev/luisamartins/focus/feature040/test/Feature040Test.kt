package dev.luisamartins.focus.feature040.test

import dev.luisamartins.focus.feature040.api.Feature040Api
import dev.luisamartins.focus.feature040.impl.Feature040Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature040Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-040", Feature040Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature040Impl.run().startsWith(Feature040Fixtures.EXPECTED_PREFIX), Feature040Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature040Impl.run().contains("|impl@"), Feature040Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature040Impl.run().contains("feature-014:api@"), Feature040Impl.run())
    }
}
