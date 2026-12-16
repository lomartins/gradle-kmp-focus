package dev.luisamartins.focus.feature032.test

import dev.luisamartins.focus.feature032.api.Feature032Api
import dev.luisamartins.focus.feature032.impl.Feature032Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature032Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-032", Feature032Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature032Impl.run().startsWith(Feature032Fixtures.EXPECTED_PREFIX), Feature032Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature032Impl.run().contains("|impl@"), Feature032Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature032Impl.run().contains("feature-014:api@"), Feature032Impl.run())
    }
}
