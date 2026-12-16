package dev.luisamartins.focus.feature003.test

import dev.luisamartins.focus.feature003.api.Feature003Api
import dev.luisamartins.focus.feature003.impl.Feature003Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature003Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-003", Feature003Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature003Impl.run().startsWith(Feature003Fixtures.EXPECTED_PREFIX), Feature003Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature003Impl.run().contains("|impl@"), Feature003Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature003Impl.run().contains("feature-000:api@"), Feature003Impl.run())
    }
}
