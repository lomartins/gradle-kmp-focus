package dev.luisamartins.focus.feature056.test

import dev.luisamartins.focus.feature056.api.Feature056Api
import dev.luisamartins.focus.feature056.impl.Feature056Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature056Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-056", Feature056Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature056Impl.run().startsWith(Feature056Fixtures.EXPECTED_PREFIX), Feature056Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature056Impl.run().contains("|impl@"), Feature056Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature056Impl.run().contains("feature-043:api@"), Feature056Impl.run())
    }
}
