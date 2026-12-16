package dev.luisamartins.focus.feature036.test

import dev.luisamartins.focus.feature036.api.Feature036Api
import dev.luisamartins.focus.feature036.impl.Feature036Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature036Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-036", Feature036Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature036Impl.run().startsWith(Feature036Fixtures.EXPECTED_PREFIX), Feature036Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature036Impl.run().contains("|impl@"), Feature036Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature036Impl.run().contains("feature-000:api@"), Feature036Impl.run())
    }
}
