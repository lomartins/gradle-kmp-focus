package dev.luisamartins.focus.feature031.test

import dev.luisamartins.focus.feature031.api.Feature031Api
import dev.luisamartins.focus.feature031.impl.Feature031Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature031Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-031", Feature031Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature031Impl.run().startsWith(Feature031Fixtures.EXPECTED_PREFIX), Feature031Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature031Impl.run().contains("|impl@"), Feature031Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature031Impl.run().contains("feature-005:api@"), Feature031Impl.run())
    }
}
