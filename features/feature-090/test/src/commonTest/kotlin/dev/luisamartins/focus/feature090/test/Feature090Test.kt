package dev.luisamartins.focus.feature090.test

import dev.luisamartins.focus.feature090.api.Feature090Api
import dev.luisamartins.focus.feature090.impl.Feature090Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature090Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-090", Feature090Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature090Impl.run().startsWith(Feature090Fixtures.EXPECTED_PREFIX), Feature090Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature090Impl.run().contains("|impl@"), Feature090Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature090Impl.run().contains("feature-058:api@"), Feature090Impl.run())
    }
}
