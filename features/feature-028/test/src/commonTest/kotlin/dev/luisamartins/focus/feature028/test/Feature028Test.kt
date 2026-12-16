package dev.luisamartins.focus.feature028.test

import dev.luisamartins.focus.feature028.api.Feature028Api
import dev.luisamartins.focus.feature028.impl.Feature028Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature028Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-028", Feature028Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature028Impl.run().startsWith(Feature028Fixtures.EXPECTED_PREFIX), Feature028Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature028Impl.run().contains("|impl@"), Feature028Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature028Impl.run().contains("feature-017:api@"), Feature028Impl.run())
    }
}
