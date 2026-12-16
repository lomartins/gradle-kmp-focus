package dev.luisamartins.focus.feature085.test

import dev.luisamartins.focus.feature085.api.Feature085Api
import dev.luisamartins.focus.feature085.impl.Feature085Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature085Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-085", Feature085Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature085Impl.run().startsWith(Feature085Fixtures.EXPECTED_PREFIX), Feature085Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature085Impl.run().contains("|impl@"), Feature085Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature085Impl.run().contains("feature-016:api@"), Feature085Impl.run())
    }
}
