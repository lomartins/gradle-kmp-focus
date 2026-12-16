package dev.luisamartins.focus.feature010.test

import dev.luisamartins.focus.feature010.api.Feature010Api
import dev.luisamartins.focus.feature010.impl.Feature010Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature010Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-010", Feature010Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature010Impl.run().startsWith(Feature010Fixtures.EXPECTED_PREFIX), Feature010Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature010Impl.run().contains("|impl@"), Feature010Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature010Impl.run().contains("feature-002:api@"), Feature010Impl.run())
    }
}
