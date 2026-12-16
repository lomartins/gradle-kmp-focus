package dev.luisamartins.focus.feature005.test

import dev.luisamartins.focus.feature005.api.Feature005Api
import dev.luisamartins.focus.feature005.impl.Feature005Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature005Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-005", Feature005Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature005Impl.run().startsWith(Feature005Fixtures.EXPECTED_PREFIX), Feature005Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature005Impl.run().contains("|impl@"), Feature005Impl.run())
    }
}
