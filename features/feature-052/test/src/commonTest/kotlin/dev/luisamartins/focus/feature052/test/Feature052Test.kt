package dev.luisamartins.focus.feature052.test

import dev.luisamartins.focus.feature052.api.Feature052Api
import dev.luisamartins.focus.feature052.impl.Feature052Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature052Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-052", Feature052Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature052Impl.run().startsWith(Feature052Fixtures.EXPECTED_PREFIX), Feature052Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature052Impl.run().contains("|impl@"), Feature052Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature052Impl.run().contains("feature-026:api@"), Feature052Impl.run())
    }
}
