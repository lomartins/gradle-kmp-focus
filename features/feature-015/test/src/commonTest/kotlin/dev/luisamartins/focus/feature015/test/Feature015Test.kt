package dev.luisamartins.focus.feature015.test

import dev.luisamartins.focus.feature015.api.Feature015Api
import dev.luisamartins.focus.feature015.impl.Feature015Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature015Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-015", Feature015Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature015Impl.run().startsWith(Feature015Fixtures.EXPECTED_PREFIX), Feature015Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature015Impl.run().contains("|impl@"), Feature015Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature015Impl.run().contains("feature-003:api@"), Feature015Impl.run())
    }
}
