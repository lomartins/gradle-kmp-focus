package dev.luisamartins.focus.feature002.test

import dev.luisamartins.focus.feature002.api.Feature002Api
import dev.luisamartins.focus.feature002.impl.Feature002Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature002Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-002", Feature002Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature002Impl.run().startsWith(Feature002Fixtures.EXPECTED_PREFIX), Feature002Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature002Impl.run().contains("|impl@"), Feature002Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature002Impl.run().contains("feature-000:api@"), Feature002Impl.run())
    }
}
