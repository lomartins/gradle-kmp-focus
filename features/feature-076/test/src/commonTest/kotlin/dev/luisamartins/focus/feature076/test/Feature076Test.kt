package dev.luisamartins.focus.feature076.test

import dev.luisamartins.focus.feature076.api.Feature076Api
import dev.luisamartins.focus.feature076.impl.Feature076Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature076Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-076", Feature076Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature076Impl.run().startsWith(Feature076Fixtures.EXPECTED_PREFIX), Feature076Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature076Impl.run().contains("|impl@"), Feature076Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature076Impl.run().contains("feature-050:api@"), Feature076Impl.run())
    }
}
