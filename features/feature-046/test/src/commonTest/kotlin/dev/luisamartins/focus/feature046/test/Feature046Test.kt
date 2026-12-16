package dev.luisamartins.focus.feature046.test

import dev.luisamartins.focus.feature046.api.Feature046Api
import dev.luisamartins.focus.feature046.impl.Feature046Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature046Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-046", Feature046Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature046Impl.run().startsWith(Feature046Fixtures.EXPECTED_PREFIX), Feature046Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature046Impl.run().contains("|impl@"), Feature046Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature046Impl.run().contains("feature-037:api@"), Feature046Impl.run())
    }
}
