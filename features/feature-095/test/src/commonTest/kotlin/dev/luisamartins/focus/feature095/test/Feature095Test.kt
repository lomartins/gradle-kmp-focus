package dev.luisamartins.focus.feature095.test

import dev.luisamartins.focus.feature095.api.Feature095Api
import dev.luisamartins.focus.feature095.impl.Feature095Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature095Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-095", Feature095Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature095Impl.run().startsWith(Feature095Fixtures.EXPECTED_PREFIX), Feature095Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature095Impl.run().contains("|impl@"), Feature095Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature095Impl.run().contains("feature-090:api@"), Feature095Impl.run())
    }
}
