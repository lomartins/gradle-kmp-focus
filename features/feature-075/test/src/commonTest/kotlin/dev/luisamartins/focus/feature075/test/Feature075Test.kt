package dev.luisamartins.focus.feature075.test

import dev.luisamartins.focus.feature075.api.Feature075Api
import dev.luisamartins.focus.feature075.impl.Feature075Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature075Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-075", Feature075Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature075Impl.run().startsWith(Feature075Fixtures.EXPECTED_PREFIX), Feature075Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature075Impl.run().contains("|impl@"), Feature075Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature075Impl.run().contains("feature-060:api@"), Feature075Impl.run())
    }
}
