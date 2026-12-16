package dev.luisamartins.focus.feature091.test

import dev.luisamartins.focus.feature091.api.Feature091Api
import dev.luisamartins.focus.feature091.impl.Feature091Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature091Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-091", Feature091Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature091Impl.run().startsWith(Feature091Fixtures.EXPECTED_PREFIX), Feature091Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature091Impl.run().contains("|impl@"), Feature091Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature091Impl.run().contains("feature-041:api@"), Feature091Impl.run())
    }
}
