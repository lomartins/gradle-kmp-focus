package dev.luisamartins.focus.feature049.test

import dev.luisamartins.focus.feature049.api.Feature049Api
import dev.luisamartins.focus.feature049.impl.Feature049Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature049Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-049", Feature049Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature049Impl.run().startsWith(Feature049Fixtures.EXPECTED_PREFIX), Feature049Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature049Impl.run().contains("|impl@"), Feature049Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature049Impl.run().contains("feature-036:api@"), Feature049Impl.run())
    }
}
