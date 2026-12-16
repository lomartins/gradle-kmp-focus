package dev.luisamartins.focus.feature001.test

import dev.luisamartins.focus.feature001.api.Feature001Api
import dev.luisamartins.focus.feature001.impl.Feature001Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature001Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-001", Feature001Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature001Impl.run().startsWith(Feature001Fixtures.EXPECTED_PREFIX), Feature001Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature001Impl.run().contains("|impl@"), Feature001Impl.run())
    }
}
