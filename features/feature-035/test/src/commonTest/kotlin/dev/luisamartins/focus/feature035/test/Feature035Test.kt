package dev.luisamartins.focus.feature035.test

import dev.luisamartins.focus.feature035.api.Feature035Api
import dev.luisamartins.focus.feature035.impl.Feature035Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature035Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-035", Feature035Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature035Impl.run().startsWith(Feature035Fixtures.EXPECTED_PREFIX), Feature035Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature035Impl.run().contains("|impl@"), Feature035Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature035Impl.run().contains("feature-032:api@"), Feature035Impl.run())
    }
}
