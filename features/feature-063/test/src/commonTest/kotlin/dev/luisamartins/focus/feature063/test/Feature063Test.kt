package dev.luisamartins.focus.feature063.test

import dev.luisamartins.focus.feature063.api.Feature063Api
import dev.luisamartins.focus.feature063.impl.Feature063Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature063Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-063", Feature063Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature063Impl.run().startsWith(Feature063Fixtures.EXPECTED_PREFIX), Feature063Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature063Impl.run().contains("|impl@"), Feature063Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature063Impl.run().contains("feature-046:api@"), Feature063Impl.run())
    }
}
