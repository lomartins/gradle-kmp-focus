package dev.luisamartins.focus.feature084.test

import dev.luisamartins.focus.feature084.api.Feature084Api
import dev.luisamartins.focus.feature084.impl.Feature084Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature084Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-084", Feature084Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature084Impl.run().startsWith(Feature084Fixtures.EXPECTED_PREFIX), Feature084Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature084Impl.run().contains("|impl@"), Feature084Impl.run())
    }
}
