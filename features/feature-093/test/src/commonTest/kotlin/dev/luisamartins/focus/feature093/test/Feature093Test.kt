package dev.luisamartins.focus.feature093.test

import dev.luisamartins.focus.feature093.api.Feature093Api
import dev.luisamartins.focus.feature093.impl.Feature093Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature093Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-093", Feature093Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature093Impl.run().startsWith(Feature093Fixtures.EXPECTED_PREFIX), Feature093Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature093Impl.run().contains("|impl@"), Feature093Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature093Impl.run().contains("feature-053:api@"), Feature093Impl.run())
    }
}
