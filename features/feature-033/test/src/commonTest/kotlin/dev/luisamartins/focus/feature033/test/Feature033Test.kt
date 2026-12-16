package dev.luisamartins.focus.feature033.test

import dev.luisamartins.focus.feature033.api.Feature033Api
import dev.luisamartins.focus.feature033.impl.Feature033Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature033Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-033", Feature033Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature033Impl.run().startsWith(Feature033Fixtures.EXPECTED_PREFIX), Feature033Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature033Impl.run().contains("|impl@"), Feature033Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature033Impl.run().contains("feature-028:api@"), Feature033Impl.run())
    }
}
