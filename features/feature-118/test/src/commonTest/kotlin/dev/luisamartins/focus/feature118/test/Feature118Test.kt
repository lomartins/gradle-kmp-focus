package dev.luisamartins.focus.feature118.test

import dev.luisamartins.focus.feature118.api.Feature118Api
import dev.luisamartins.focus.feature118.impl.Feature118Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature118Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-118", Feature118Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature118Impl.run().startsWith(Feature118Fixtures.EXPECTED_PREFIX), Feature118Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature118Impl.run().contains("|impl@"), Feature118Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature118Impl.run().contains("feature-088:api@"), Feature118Impl.run())
    }
}
