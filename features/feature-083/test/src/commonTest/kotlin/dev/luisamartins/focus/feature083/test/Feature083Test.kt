package dev.luisamartins.focus.feature083.test

import dev.luisamartins.focus.feature083.api.Feature083Api
import dev.luisamartins.focus.feature083.impl.Feature083Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature083Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-083", Feature083Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature083Impl.run().startsWith(Feature083Fixtures.EXPECTED_PREFIX), Feature083Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature083Impl.run().contains("|impl@"), Feature083Impl.run())
    }
}
