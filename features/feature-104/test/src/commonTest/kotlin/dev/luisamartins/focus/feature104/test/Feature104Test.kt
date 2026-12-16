package dev.luisamartins.focus.feature104.test

import dev.luisamartins.focus.feature104.api.Feature104Api
import dev.luisamartins.focus.feature104.impl.Feature104Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature104Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-104", Feature104Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature104Impl.run().startsWith(Feature104Fixtures.EXPECTED_PREFIX), Feature104Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature104Impl.run().contains("|impl@"), Feature104Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature104Impl.run().contains("feature-061:api@"), Feature104Impl.run())
    }
}
