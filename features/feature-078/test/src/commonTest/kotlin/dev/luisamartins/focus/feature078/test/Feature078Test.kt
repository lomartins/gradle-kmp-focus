package dev.luisamartins.focus.feature078.test

import dev.luisamartins.focus.feature078.api.Feature078Api
import dev.luisamartins.focus.feature078.impl.Feature078Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature078Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-078", Feature078Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature078Impl.run().startsWith(Feature078Fixtures.EXPECTED_PREFIX), Feature078Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature078Impl.run().contains("|impl@"), Feature078Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature078Impl.run().contains("feature-063:api@"), Feature078Impl.run())
    }
}
