package dev.luisamartins.focus.feature096.test

import dev.luisamartins.focus.feature096.api.Feature096Api
import dev.luisamartins.focus.feature096.impl.Feature096Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature096Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-096", Feature096Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature096Impl.run().startsWith(Feature096Fixtures.EXPECTED_PREFIX), Feature096Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature096Impl.run().contains("|impl@"), Feature096Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature096Impl.run().contains("feature-006:api@"), Feature096Impl.run())
    }
}
