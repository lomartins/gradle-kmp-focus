package dev.luisamartins.focus.feature011.test

import dev.luisamartins.focus.feature011.api.Feature011Api
import dev.luisamartins.focus.feature011.impl.Feature011Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature011Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-011", Feature011Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature011Impl.run().startsWith(Feature011Fixtures.EXPECTED_PREFIX), Feature011Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature011Impl.run().contains("|impl@"), Feature011Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature011Impl.run().contains("feature-007:api@"), Feature011Impl.run())
    }
}
