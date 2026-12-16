package dev.luisamartins.focus.feature114.test

import dev.luisamartins.focus.feature114.api.Feature114Api
import dev.luisamartins.focus.feature114.impl.Feature114Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature114Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-114", Feature114Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature114Impl.run().startsWith(Feature114Fixtures.EXPECTED_PREFIX), Feature114Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature114Impl.run().contains("|impl@"), Feature114Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature114Impl.run().contains("feature-023:api@"), Feature114Impl.run())
    }
}
