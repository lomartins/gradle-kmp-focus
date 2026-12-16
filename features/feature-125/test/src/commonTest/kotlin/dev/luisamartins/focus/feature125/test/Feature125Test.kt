package dev.luisamartins.focus.feature125.test

import dev.luisamartins.focus.feature125.api.Feature125Api
import dev.luisamartins.focus.feature125.impl.Feature125Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature125Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-125", Feature125Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature125Impl.run().startsWith(Feature125Fixtures.EXPECTED_PREFIX), Feature125Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature125Impl.run().contains("|impl@"), Feature125Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature125Impl.run().contains("feature-011:api@"), Feature125Impl.run())
    }
}
