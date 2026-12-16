package dev.luisamartins.focus.feature124.test

import dev.luisamartins.focus.feature124.api.Feature124Api
import dev.luisamartins.focus.feature124.impl.Feature124Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature124Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-124", Feature124Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature124Impl.run().startsWith(Feature124Fixtures.EXPECTED_PREFIX), Feature124Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature124Impl.run().contains("|impl@"), Feature124Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature124Impl.run().contains("feature-007:api@"), Feature124Impl.run())
    }
}
