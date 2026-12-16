package dev.luisamartins.focus.feature023.test

import dev.luisamartins.focus.feature023.api.Feature023Api
import dev.luisamartins.focus.feature023.impl.Feature023Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature023Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-023", Feature023Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature023Impl.run().startsWith(Feature023Fixtures.EXPECTED_PREFIX), Feature023Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature023Impl.run().contains("|impl@"), Feature023Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature023Impl.run().contains("feature-000:api@"), Feature023Impl.run())
    }
}
