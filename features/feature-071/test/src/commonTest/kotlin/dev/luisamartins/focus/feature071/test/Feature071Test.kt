package dev.luisamartins.focus.feature071.test

import dev.luisamartins.focus.feature071.api.Feature071Api
import dev.luisamartins.focus.feature071.impl.Feature071Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature071Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-071", Feature071Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature071Impl.run().startsWith(Feature071Fixtures.EXPECTED_PREFIX), Feature071Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature071Impl.run().contains("|impl@"), Feature071Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature071Impl.run().contains("feature-069:api@"), Feature071Impl.run())
    }
}
