package dev.luisamartins.focus.feature016.test

import dev.luisamartins.focus.feature016.api.Feature016Api
import dev.luisamartins.focus.feature016.impl.Feature016Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature016Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-016", Feature016Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature016Impl.run().startsWith(Feature016Fixtures.EXPECTED_PREFIX), Feature016Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature016Impl.run().contains("|impl@"), Feature016Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature016Impl.run().contains("feature-012:api@"), Feature016Impl.run())
    }
}
