package dev.luisamartins.focus.feature006.test

import dev.luisamartins.focus.feature006.api.Feature006Api
import dev.luisamartins.focus.feature006.impl.Feature006Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature006Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-006", Feature006Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature006Impl.run().startsWith(Feature006Fixtures.EXPECTED_PREFIX), Feature006Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature006Impl.run().contains("|impl@"), Feature006Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature006Impl.run().contains("feature-002:api@"), Feature006Impl.run())
    }
}
