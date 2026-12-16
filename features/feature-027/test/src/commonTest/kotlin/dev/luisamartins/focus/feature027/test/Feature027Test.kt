package dev.luisamartins.focus.feature027.test

import dev.luisamartins.focus.feature027.api.Feature027Api
import dev.luisamartins.focus.feature027.impl.Feature027Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature027Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-027", Feature027Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature027Impl.run().startsWith(Feature027Fixtures.EXPECTED_PREFIX), Feature027Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature027Impl.run().contains("|impl@"), Feature027Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature027Impl.run().contains("feature-012:api@"), Feature027Impl.run())
    }
}
