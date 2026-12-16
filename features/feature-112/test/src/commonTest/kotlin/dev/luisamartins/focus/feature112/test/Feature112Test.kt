package dev.luisamartins.focus.feature112.test

import dev.luisamartins.focus.feature112.api.Feature112Api
import dev.luisamartins.focus.feature112.impl.Feature112Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature112Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-112", Feature112Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature112Impl.run().startsWith(Feature112Fixtures.EXPECTED_PREFIX), Feature112Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature112Impl.run().contains("|impl@"), Feature112Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature112Impl.run().contains("feature-020:api@"), Feature112Impl.run())
    }
}
