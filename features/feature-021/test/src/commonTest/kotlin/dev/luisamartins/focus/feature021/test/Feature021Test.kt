package dev.luisamartins.focus.feature021.test

import dev.luisamartins.focus.feature021.api.Feature021Api
import dev.luisamartins.focus.feature021.impl.Feature021Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature021Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-021", Feature021Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature021Impl.run().startsWith(Feature021Fixtures.EXPECTED_PREFIX), Feature021Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature021Impl.run().contains("|impl@"), Feature021Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature021Impl.run().contains("feature-005:api@"), Feature021Impl.run())
    }
}
