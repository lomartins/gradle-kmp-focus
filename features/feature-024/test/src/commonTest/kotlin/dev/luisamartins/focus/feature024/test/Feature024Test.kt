package dev.luisamartins.focus.feature024.test

import dev.luisamartins.focus.feature024.api.Feature024Api
import dev.luisamartins.focus.feature024.impl.Feature024Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature024Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-024", Feature024Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature024Impl.run().startsWith(Feature024Fixtures.EXPECTED_PREFIX), Feature024Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature024Impl.run().contains("|impl@"), Feature024Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature024Impl.run().contains("feature-005:api@"), Feature024Impl.run())
    }
}
