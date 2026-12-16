package dev.luisamartins.focus.feature069.test

import dev.luisamartins.focus.feature069.api.Feature069Api
import dev.luisamartins.focus.feature069.impl.Feature069Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature069Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-069", Feature069Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature069Impl.run().startsWith(Feature069Fixtures.EXPECTED_PREFIX), Feature069Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature069Impl.run().contains("|impl@"), Feature069Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature069Impl.run().contains("feature-068:api@"), Feature069Impl.run())
    }
}
