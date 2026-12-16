package dev.luisamartins.focus.feature025.test

import dev.luisamartins.focus.feature025.api.Feature025Api
import dev.luisamartins.focus.feature025.impl.Feature025Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature025Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-025", Feature025Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature025Impl.run().startsWith(Feature025Fixtures.EXPECTED_PREFIX), Feature025Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature025Impl.run().contains("|impl@"), Feature025Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature025Impl.run().contains("feature-013:api@"), Feature025Impl.run())
    }
}
