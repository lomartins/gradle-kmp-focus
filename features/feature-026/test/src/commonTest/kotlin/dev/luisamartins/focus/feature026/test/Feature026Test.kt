package dev.luisamartins.focus.feature026.test

import dev.luisamartins.focus.feature026.api.Feature026Api
import dev.luisamartins.focus.feature026.impl.Feature026Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature026Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-026", Feature026Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature026Impl.run().startsWith(Feature026Fixtures.EXPECTED_PREFIX), Feature026Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature026Impl.run().contains("|impl@"), Feature026Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature026Impl.run().contains("feature-005:api@"), Feature026Impl.run())
    }
}
