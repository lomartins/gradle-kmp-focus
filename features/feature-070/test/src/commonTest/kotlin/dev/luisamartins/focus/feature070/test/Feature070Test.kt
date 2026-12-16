package dev.luisamartins.focus.feature070.test

import dev.luisamartins.focus.feature070.api.Feature070Api
import dev.luisamartins.focus.feature070.impl.Feature070Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature070Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-070", Feature070Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature070Impl.run().startsWith(Feature070Fixtures.EXPECTED_PREFIX), Feature070Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature070Impl.run().contains("|impl@"), Feature070Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature070Impl.run().contains("feature-062:api@"), Feature070Impl.run())
    }
}
