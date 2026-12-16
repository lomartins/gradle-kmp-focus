package dev.luisamartins.focus.feature065.test

import dev.luisamartins.focus.feature065.api.Feature065Api
import dev.luisamartins.focus.feature065.impl.Feature065Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature065Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-065", Feature065Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature065Impl.run().startsWith(Feature065Fixtures.EXPECTED_PREFIX), Feature065Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature065Impl.run().contains("|impl@"), Feature065Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature065Impl.run().contains("feature-027:api@"), Feature065Impl.run())
    }
}
