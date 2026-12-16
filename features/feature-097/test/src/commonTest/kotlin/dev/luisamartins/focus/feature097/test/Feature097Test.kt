package dev.luisamartins.focus.feature097.test

import dev.luisamartins.focus.feature097.api.Feature097Api
import dev.luisamartins.focus.feature097.impl.Feature097Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature097Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-097", Feature097Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature097Impl.run().startsWith(Feature097Fixtures.EXPECTED_PREFIX), Feature097Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature097Impl.run().contains("|impl@"), Feature097Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature097Impl.run().contains("feature-009:api@"), Feature097Impl.run())
    }
}
