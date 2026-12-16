package dev.luisamartins.focus.feature088.test

import dev.luisamartins.focus.feature088.api.Feature088Api
import dev.luisamartins.focus.feature088.impl.Feature088Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature088Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-088", Feature088Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature088Impl.run().startsWith(Feature088Fixtures.EXPECTED_PREFIX), Feature088Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature088Impl.run().contains("|impl@"), Feature088Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature088Impl.run().contains("feature-025:api@"), Feature088Impl.run())
    }
}
