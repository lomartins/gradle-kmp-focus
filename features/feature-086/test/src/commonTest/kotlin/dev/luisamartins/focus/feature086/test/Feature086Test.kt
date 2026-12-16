package dev.luisamartins.focus.feature086.test

import dev.luisamartins.focus.feature086.api.Feature086Api
import dev.luisamartins.focus.feature086.impl.Feature086Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature086Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-086", Feature086Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature086Impl.run().startsWith(Feature086Fixtures.EXPECTED_PREFIX), Feature086Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature086Impl.run().contains("|impl@"), Feature086Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature086Impl.run().contains("feature-042:api@"), Feature086Impl.run())
    }
}
