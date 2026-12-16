package dev.luisamartins.focus.feature122.test

import dev.luisamartins.focus.feature122.api.Feature122Api
import dev.luisamartins.focus.feature122.impl.Feature122Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature122Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-122", Feature122Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature122Impl.run().startsWith(Feature122Fixtures.EXPECTED_PREFIX), Feature122Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature122Impl.run().contains("|impl@"), Feature122Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature122Impl.run().contains("feature-119:api@"), Feature122Impl.run())
    }
}
