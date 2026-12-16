package dev.luisamartins.focus.feature110.test

import dev.luisamartins.focus.feature110.api.Feature110Api
import dev.luisamartins.focus.feature110.impl.Feature110Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature110Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-110", Feature110Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature110Impl.run().startsWith(Feature110Fixtures.EXPECTED_PREFIX), Feature110Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature110Impl.run().contains("|impl@"), Feature110Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature110Impl.run().contains("feature-024:api@"), Feature110Impl.run())
    }
}
