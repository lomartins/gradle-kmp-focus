package dev.luisamartins.focus.feature074.test

import dev.luisamartins.focus.feature074.api.Feature074Api
import dev.luisamartins.focus.feature074.impl.Feature074Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature074Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-074", Feature074Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature074Impl.run().startsWith(Feature074Fixtures.EXPECTED_PREFIX), Feature074Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature074Impl.run().contains("|impl@"), Feature074Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature074Impl.run().contains("feature-021:api@"), Feature074Impl.run())
    }
}
