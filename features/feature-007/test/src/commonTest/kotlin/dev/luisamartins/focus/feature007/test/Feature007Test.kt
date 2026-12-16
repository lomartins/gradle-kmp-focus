package dev.luisamartins.focus.feature007.test

import dev.luisamartins.focus.feature007.api.Feature007Api
import dev.luisamartins.focus.feature007.impl.Feature007Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature007Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-007", Feature007Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature007Impl.run().startsWith(Feature007Fixtures.EXPECTED_PREFIX), Feature007Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature007Impl.run().contains("|impl@"), Feature007Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature007Impl.run().contains("feature-002:api@"), Feature007Impl.run())
    }
}
