package dev.luisamartins.focus.feature098.test

import dev.luisamartins.focus.feature098.api.Feature098Api
import dev.luisamartins.focus.feature098.impl.Feature098Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature098Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-098", Feature098Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature098Impl.run().startsWith(Feature098Fixtures.EXPECTED_PREFIX), Feature098Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature098Impl.run().contains("|impl@"), Feature098Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature098Impl.run().contains("feature-092:api@"), Feature098Impl.run())
    }
}
