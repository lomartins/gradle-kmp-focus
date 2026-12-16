package dev.luisamartins.focus.feature043.impl

import dev.luisamartins.focus.feature043.api.Feature043Api
import dev.luisamartins.focus.feature029.api.Feature029Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature043Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature029Api.describe(),
        )
        return Feature043Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
