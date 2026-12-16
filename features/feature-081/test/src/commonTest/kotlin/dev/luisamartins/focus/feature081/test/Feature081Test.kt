package dev.luisamartins.focus.feature081.test

import dev.luisamartins.focus.feature081.api.Feature081Api
import dev.luisamartins.focus.feature081.impl.Feature081Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature081Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-081", Feature081Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature081Impl.run().startsWith(Feature081Fixtures.EXPECTED_PREFIX), Feature081Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature081Impl.run().contains("|impl@"), Feature081Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature081Impl.run().contains("feature-008:api@"), Feature081Impl.run())
    }
}
