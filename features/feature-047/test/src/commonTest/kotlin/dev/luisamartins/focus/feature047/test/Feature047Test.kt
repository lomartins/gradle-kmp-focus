package dev.luisamartins.focus.feature047.test

import dev.luisamartins.focus.feature047.api.Feature047Api
import dev.luisamartins.focus.feature047.impl.Feature047Impl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Feature047Test {
    @Test
    fun apiIdIsStable() {
        assertEquals("feature-047", Feature047Api.ID)
    }

    @Test
    fun implExposesItsOwnApi() {
        assertTrue(Feature047Impl.run().startsWith(Feature047Fixtures.EXPECTED_PREFIX), Feature047Impl.run())
    }

    @Test
    fun platformActualIsLinked() {
        assertTrue(Feature047Impl.run().contains("|impl@"), Feature047Impl.run())
    }
}
