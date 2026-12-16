package dev.luisamartins.focus.feature064.test

import dev.luisamartins.focus.feature064.api.Feature064Api
import dev.luisamartins.focus.feature064.impl.Feature064Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature064Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-064", Feature064Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature064Impl.run().startsWith(Feature064Fixtures.EXPECTED_PREFIX), Feature064Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature064Impl.run().contains("|impl@"), Feature064Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature064Impl.run().contains("feature-057:api@"), Feature064Impl.run())
    }
}
