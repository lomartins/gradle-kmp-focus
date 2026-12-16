package dev.luisamartins.focus.feature061.test

import dev.luisamartins.focus.feature061.api.Feature061Api
import dev.luisamartins.focus.feature061.impl.Feature061Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature061Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-061", Feature061Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature061Impl.run().startsWith(Feature061Fixtures.EXPECTED_PREFIX), Feature061Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature061Impl.run().contains("|impl@"), Feature061Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature061Impl.run().contains("feature-039:api@"), Feature061Impl.run())
    }
}
