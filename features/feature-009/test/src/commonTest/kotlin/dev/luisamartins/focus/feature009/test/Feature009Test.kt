package dev.luisamartins.focus.feature009.test

import dev.luisamartins.focus.feature009.api.Feature009Api
import dev.luisamartins.focus.feature009.impl.Feature009Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature009Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-009", Feature009Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature009Impl.run().startsWith(Feature009Fixtures.EXPECTED_PREFIX), Feature009Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature009Impl.run().contains("|impl@"), Feature009Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature009Impl.run().contains("feature-002:api@"), Feature009Impl.run())
    }
}
