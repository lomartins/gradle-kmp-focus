package dev.luisamartins.focus.feature089.test

import dev.luisamartins.focus.feature089.api.Feature089Api
import dev.luisamartins.focus.feature089.impl.Feature089Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature089Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-089", Feature089Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature089Impl.run().startsWith(Feature089Fixtures.EXPECTED_PREFIX), Feature089Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature089Impl.run().contains("|impl@"), Feature089Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature089Impl.run().contains("feature-022:api@"), Feature089Impl.run())
    }
}
