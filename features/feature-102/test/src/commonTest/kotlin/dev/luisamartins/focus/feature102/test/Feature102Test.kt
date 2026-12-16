package dev.luisamartins.focus.feature102.test

import dev.luisamartins.focus.feature102.api.Feature102Api
import dev.luisamartins.focus.feature102.impl.Feature102Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature102Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-102", Feature102Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature102Impl.run().startsWith(Feature102Fixtures.EXPECTED_PREFIX), Feature102Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature102Impl.run().contains("|impl@"), Feature102Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature102Impl.run().contains("feature-056:api@"), Feature102Impl.run())
    }
}
