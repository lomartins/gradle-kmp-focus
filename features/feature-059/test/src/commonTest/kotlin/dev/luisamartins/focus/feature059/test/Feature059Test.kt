package dev.luisamartins.focus.feature059.test

import dev.luisamartins.focus.feature059.api.Feature059Api
import dev.luisamartins.focus.feature059.impl.Feature059Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature059Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-059", Feature059Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature059Impl.run().startsWith(Feature059Fixtures.EXPECTED_PREFIX), Feature059Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature059Impl.run().contains("|impl@"), Feature059Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature059Impl.run().contains("feature-044:api@"), Feature059Impl.run())
    }
}
