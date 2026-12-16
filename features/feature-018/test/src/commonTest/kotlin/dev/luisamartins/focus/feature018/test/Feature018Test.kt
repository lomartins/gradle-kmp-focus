package dev.luisamartins.focus.feature018.test

import dev.luisamartins.focus.feature018.api.Feature018Api
import dev.luisamartins.focus.feature018.impl.Feature018Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature018Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-018", Feature018Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature018Impl.run().startsWith(Feature018Fixtures.EXPECTED_PREFIX), Feature018Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature018Impl.run().contains("|impl@"), Feature018Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature018Impl.run().contains("feature-001:api@"), Feature018Impl.run())
    }
}
