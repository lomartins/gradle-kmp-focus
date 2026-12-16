package dev.luisamartins.focus.feature062.test

import dev.luisamartins.focus.feature062.api.Feature062Api
import dev.luisamartins.focus.feature062.impl.Feature062Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature062Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-062", Feature062Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature062Impl.run().startsWith(Feature062Fixtures.EXPECTED_PREFIX), Feature062Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature062Impl.run().contains("|impl@"), Feature062Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature062Impl.run().contains("feature-038:api@"), Feature062Impl.run())
    }
}
