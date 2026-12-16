package dev.luisamartins.focus.feature055.test

import dev.luisamartins.focus.feature055.api.Feature055Api
import dev.luisamartins.focus.feature055.impl.Feature055Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature055Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-055", Feature055Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature055Impl.run().startsWith(Feature055Fixtures.EXPECTED_PREFIX), Feature055Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature055Impl.run().contains("|impl@"), Feature055Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature055Impl.run().contains("feature-015:api@"), Feature055Impl.run())
    }
}
