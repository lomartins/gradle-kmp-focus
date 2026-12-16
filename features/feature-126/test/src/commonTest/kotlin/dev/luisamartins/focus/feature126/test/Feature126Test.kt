package dev.luisamartins.focus.feature126.test

import dev.luisamartins.focus.feature126.api.Feature126Api
import dev.luisamartins.focus.feature126.impl.Feature126Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature126Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-126", Feature126Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature126Impl.run().startsWith(Feature126Fixtures.EXPECTED_PREFIX), Feature126Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature126Impl.run().contains("|impl@"), Feature126Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature126Impl.run().contains("feature-002:api@"), Feature126Impl.run())
    }
}
