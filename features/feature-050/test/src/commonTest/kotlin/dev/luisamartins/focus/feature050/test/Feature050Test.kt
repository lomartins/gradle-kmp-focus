package dev.luisamartins.focus.feature050.test

import dev.luisamartins.focus.feature050.api.Feature050Api
import dev.luisamartins.focus.feature050.impl.Feature050Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature050Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-050", Feature050Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature050Impl.run().startsWith(Feature050Fixtures.EXPECTED_PREFIX), Feature050Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature050Impl.run().contains("|impl@"), Feature050Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature050Impl.run().contains("feature-048:api@"), Feature050Impl.run())
    }
}
