package dev.luisamartins.focus.feature060.test

import dev.luisamartins.focus.feature060.api.Feature060Api
import dev.luisamartins.focus.feature060.impl.Feature060Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature060Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-060", Feature060Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature060Impl.run().startsWith(Feature060Fixtures.EXPECTED_PREFIX), Feature060Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature060Impl.run().contains("|impl@"), Feature060Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature060Impl.run().contains("feature-004:api@"), Feature060Impl.run())
    }
}
