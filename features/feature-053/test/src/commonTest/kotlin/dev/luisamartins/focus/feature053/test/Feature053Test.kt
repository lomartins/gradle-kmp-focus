package dev.luisamartins.focus.feature053.test

import dev.luisamartins.focus.feature053.api.Feature053Api
import dev.luisamartins.focus.feature053.impl.Feature053Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature053Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-053", Feature053Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature053Impl.run().startsWith(Feature053Fixtures.EXPECTED_PREFIX), Feature053Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature053Impl.run().contains("|impl@"), Feature053Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature053Impl.run().contains("feature-005:api@"), Feature053Impl.run())
    }
}
