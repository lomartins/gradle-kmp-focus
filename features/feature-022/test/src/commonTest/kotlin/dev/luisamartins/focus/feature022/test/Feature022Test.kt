package dev.luisamartins.focus.feature022.test

import dev.luisamartins.focus.feature022.api.Feature022Api
import dev.luisamartins.focus.feature022.impl.Feature022Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature022Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-022", Feature022Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature022Impl.run().startsWith(Feature022Fixtures.EXPECTED_PREFIX), Feature022Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature022Impl.run().contains("|impl@"), Feature022Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature022Impl.run().contains("feature-011:api@"), Feature022Impl.run())
    }
}
