package dev.luisamartins.focus.feature038.test

import dev.luisamartins.focus.feature038.api.Feature038Api
import dev.luisamartins.focus.feature038.impl.Feature038Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature038Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-038", Feature038Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature038Impl.run().startsWith(Feature038Fixtures.EXPECTED_PREFIX), Feature038Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature038Impl.run().contains("|impl@"), Feature038Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature038Impl.run().contains("feature-011:api@"), Feature038Impl.run())
    }
}
