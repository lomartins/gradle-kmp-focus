package dev.luisamartins.focus.feature087.test

import dev.luisamartins.focus.feature087.api.Feature087Api
import dev.luisamartins.focus.feature087.impl.Feature087Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature087Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-087", Feature087Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature087Impl.run().startsWith(Feature087Fixtures.EXPECTED_PREFIX), Feature087Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature087Impl.run().contains("|impl@"), Feature087Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature087Impl.run().contains("feature-034:api@"), Feature087Impl.run())
    }
}
