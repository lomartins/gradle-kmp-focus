package dev.luisamartins.focus.feature073.test

import dev.luisamartins.focus.feature073.api.Feature073Api
import dev.luisamartins.focus.feature073.impl.Feature073Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature073Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-073", Feature073Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature073Impl.run().startsWith(Feature073Fixtures.EXPECTED_PREFIX), Feature073Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature073Impl.run().contains("|impl@"), Feature073Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature073Impl.run().contains("feature-040:api@"), Feature073Impl.run())
    }
}
