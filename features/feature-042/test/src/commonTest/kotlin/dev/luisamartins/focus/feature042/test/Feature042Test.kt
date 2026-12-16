package dev.luisamartins.focus.feature042.test

import dev.luisamartins.focus.feature042.api.Feature042Api
import dev.luisamartins.focus.feature042.impl.Feature042Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature042Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-042", Feature042Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature042Impl.run().startsWith(Feature042Fixtures.EXPECTED_PREFIX), Feature042Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature042Impl.run().contains("|impl@"), Feature042Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature042Impl.run().contains("feature-008:api@"), Feature042Impl.run())
    }
}
