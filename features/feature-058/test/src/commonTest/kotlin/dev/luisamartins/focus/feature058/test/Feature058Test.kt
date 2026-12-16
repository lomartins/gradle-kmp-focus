package dev.luisamartins.focus.feature058.test

import dev.luisamartins.focus.feature058.api.Feature058Api
import dev.luisamartins.focus.feature058.impl.Feature058Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature058Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-058", Feature058Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature058Impl.run().startsWith(Feature058Fixtures.EXPECTED_PREFIX), Feature058Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature058Impl.run().contains("|impl@"), Feature058Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature058Impl.run().contains("feature-012:api@"), Feature058Impl.run())
    }
}
