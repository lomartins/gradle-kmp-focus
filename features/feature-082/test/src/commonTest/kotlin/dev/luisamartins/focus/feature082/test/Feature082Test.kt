package dev.luisamartins.focus.feature082.test

import dev.luisamartins.focus.feature082.api.Feature082Api
import dev.luisamartins.focus.feature082.impl.Feature082Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature082Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-082", Feature082Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature082Impl.run().startsWith(Feature082Fixtures.EXPECTED_PREFIX), Feature082Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature082Impl.run().contains("|impl@"), Feature082Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature082Impl.run().contains("feature-003:api@"), Feature082Impl.run())
    }
}
