package dev.luisamartins.focus.feature013.test

import dev.luisamartins.focus.feature013.api.Feature013Api
import dev.luisamartins.focus.feature013.impl.Feature013Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature013Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-013", Feature013Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature013Impl.run().startsWith(Feature013Fixtures.EXPECTED_PREFIX), Feature013Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature013Impl.run().contains("|impl@"), Feature013Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature013Impl.run().contains("feature-000:api@"), Feature013Impl.run())
    }
}
