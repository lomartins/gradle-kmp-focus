package dev.luisamartins.focus.feature107.test

import dev.luisamartins.focus.feature107.api.Feature107Api
import dev.luisamartins.focus.feature107.impl.Feature107Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature107Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-107", Feature107Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature107Impl.run().startsWith(Feature107Fixtures.EXPECTED_PREFIX), Feature107Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature107Impl.run().contains("|impl@"), Feature107Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature107Impl.run().contains("feature-006:api@"), Feature107Impl.run())
    }
}
