package dev.luisamartins.focus.feature111.test

import dev.luisamartins.focus.feature111.api.Feature111Api
import dev.luisamartins.focus.feature111.impl.Feature111Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature111Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-111", Feature111Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature111Impl.run().startsWith(Feature111Fixtures.EXPECTED_PREFIX), Feature111Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature111Impl.run().contains("|impl@"), Feature111Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature111Impl.run().contains("feature-045:api@"), Feature111Impl.run())
    }
}
