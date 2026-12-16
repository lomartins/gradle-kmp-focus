package dev.luisamartins.focus.feature041.test

import dev.luisamartins.focus.feature041.api.Feature041Api
import dev.luisamartins.focus.feature041.impl.Feature041Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature041Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-041", Feature041Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature041Impl.run().startsWith(Feature041Fixtures.EXPECTED_PREFIX), Feature041Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature041Impl.run().contains("|impl@"), Feature041Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature041Impl.run().contains("feature-004:api@"), Feature041Impl.run())
    }
}
