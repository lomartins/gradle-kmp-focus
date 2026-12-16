package dev.luisamartins.focus.feature109.test

import dev.luisamartins.focus.feature109.api.Feature109Api
import dev.luisamartins.focus.feature109.impl.Feature109Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature109Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-109", Feature109Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature109Impl.run().startsWith(Feature109Fixtures.EXPECTED_PREFIX), Feature109Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature109Impl.run().contains("|impl@"), Feature109Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature109Impl.run().contains("feature-029:api@"), Feature109Impl.run())
    }
}
