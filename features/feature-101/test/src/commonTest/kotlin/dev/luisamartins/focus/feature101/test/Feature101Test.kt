package dev.luisamartins.focus.feature101.test

import dev.luisamartins.focus.feature101.api.Feature101Api
import dev.luisamartins.focus.feature101.impl.Feature101Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature101Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-101", Feature101Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature101Impl.run().startsWith(Feature101Fixtures.EXPECTED_PREFIX), Feature101Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature101Impl.run().contains("|impl@"), Feature101Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature101Impl.run().contains("feature-036:api@"), Feature101Impl.run())
    }
}
