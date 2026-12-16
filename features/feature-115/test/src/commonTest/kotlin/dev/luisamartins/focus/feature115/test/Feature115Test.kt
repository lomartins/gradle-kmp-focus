package dev.luisamartins.focus.feature115.test

import dev.luisamartins.focus.feature115.api.Feature115Api
import dev.luisamartins.focus.feature115.impl.Feature115Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature115Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-115", Feature115Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature115Impl.run().startsWith(Feature115Fixtures.EXPECTED_PREFIX), Feature115Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature115Impl.run().contains("|impl@"), Feature115Impl.run())
    }
}
