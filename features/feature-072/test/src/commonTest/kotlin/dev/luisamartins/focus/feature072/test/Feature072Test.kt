package dev.luisamartins.focus.feature072.test

import dev.luisamartins.focus.feature072.api.Feature072Api
import dev.luisamartins.focus.feature072.impl.Feature072Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature072Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-072", Feature072Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature072Impl.run().startsWith(Feature072Fixtures.EXPECTED_PREFIX), Feature072Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature072Impl.run().contains("|impl@"), Feature072Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature072Impl.run().contains("feature-069:api@"), Feature072Impl.run())
    }
}
