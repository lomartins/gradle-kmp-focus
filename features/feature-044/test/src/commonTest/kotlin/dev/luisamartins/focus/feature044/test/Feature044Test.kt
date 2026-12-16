package dev.luisamartins.focus.feature044.test

import dev.luisamartins.focus.feature044.api.Feature044Api
import dev.luisamartins.focus.feature044.impl.Feature044Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature044Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-044", Feature044Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature044Impl.run().startsWith(Feature044Fixtures.EXPECTED_PREFIX), Feature044Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature044Impl.run().contains("|impl@"), Feature044Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature044Impl.run().contains("feature-007:api@"), Feature044Impl.run())
    }
}
