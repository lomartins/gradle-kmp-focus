package dev.luisamartins.focus.feature108.test

import dev.luisamartins.focus.feature108.api.Feature108Api
import dev.luisamartins.focus.feature108.impl.Feature108Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature108Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-108", Feature108Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature108Impl.run().startsWith(Feature108Fixtures.EXPECTED_PREFIX), Feature108Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature108Impl.run().contains("|impl@"), Feature108Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature108Impl.run().contains("feature-087:api@"), Feature108Impl.run())
    }
}
