package dev.luisamartins.focus.feature077.test

import dev.luisamartins.focus.feature077.api.Feature077Api
import dev.luisamartins.focus.feature077.impl.Feature077Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature077Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-077", Feature077Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature077Impl.run().startsWith(Feature077Fixtures.EXPECTED_PREFIX), Feature077Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature077Impl.run().contains("|impl@"), Feature077Impl.run())
    }

    @Test
    fun crossFeatureDependencyIsExercised() {
        assertTrue(Feature077Impl.run().contains("feature-037:api@"), Feature077Impl.run())
    }
}
