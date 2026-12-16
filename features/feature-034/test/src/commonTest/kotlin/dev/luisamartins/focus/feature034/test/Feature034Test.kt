package dev.luisamartins.focus.feature034.test

import dev.luisamartins.focus.feature034.api.Feature034Api
import dev.luisamartins.focus.feature034.impl.Feature034Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature034Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-034", Feature034Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature034Impl.run().startsWith(Feature034Fixtures.EXPECTED_PREFIX), Feature034Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature034Impl.run().contains("|impl@"), Feature034Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature034Impl.run().contains("feature-023:api@"), Feature034Impl.run())
    }
}
