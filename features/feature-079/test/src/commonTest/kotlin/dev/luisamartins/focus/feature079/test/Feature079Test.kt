package dev.luisamartins.focus.feature079.test

import dev.luisamartins.focus.feature079.api.Feature079Api
import dev.luisamartins.focus.feature079.impl.Feature079Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature079Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-079", Feature079Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature079Impl.run().startsWith(Feature079Fixtures.EXPECTED_PREFIX), Feature079Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature079Impl.run().contains("|impl@"), Feature079Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature079Impl.run().contains("feature-013:api@"), Feature079Impl.run())
    }
}
