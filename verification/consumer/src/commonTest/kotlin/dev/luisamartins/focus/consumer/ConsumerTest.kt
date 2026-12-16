package dev.luisamartins.focus.consumer

import dev.luisamartins.focus.feature100.api.Feature100Api
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Resolves the published artifact, its Gradle Module Metadata and its transitive `api` dependency
 * on `:platform` (which itself re-exports `:platform-core`). If the staged repository is missing
 * part of the closure, this module does not even compile.
 */
class ConsumerTest {
    @Test
    fun resolvesPublishedApi() {
        assertEquals("feature-100", Feature100Api.ID)
    }

    @Test
    fun transitiveApiDependencyIsVisible() {
        val described = Feature100Api.describe()
        assertTrue(described.contains("platform@jvm"), described)
        assertTrue(described.contains("platform-core@jvm"), described)
    }
}
