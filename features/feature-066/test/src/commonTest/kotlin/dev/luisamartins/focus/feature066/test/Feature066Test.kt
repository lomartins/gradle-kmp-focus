package dev.luisamartins.focus.feature066.test

import dev.luisamartins.focus.feature066.api.Feature066Api
import dev.luisamartins.focus.feature066.impl.Feature066Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature066Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-066", Feature066Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature066Impl.run().startsWith(Feature066Fixtures.EXPECTED_PREFIX), Feature066Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature066Impl.run().contains("|impl@"), Feature066Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature066Impl.run().contains("feature-058:api@"), Feature066Impl.run())
    }
}
