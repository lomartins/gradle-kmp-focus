package dev.luisamartins.focus.feature121.test

import dev.luisamartins.focus.feature121.api.Feature121Api
import dev.luisamartins.focus.feature121.impl.Feature121Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature121Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-121", Feature121Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature121Impl.run().startsWith(Feature121Fixtures.EXPECTED_PREFIX), Feature121Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature121Impl.run().contains("|impl@"), Feature121Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature121Impl.run().contains("feature-059:api@"), Feature121Impl.run())
    }
}
