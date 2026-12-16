package dev.luisamartins.focus.feature056.impl

import dev.luisamartins.focus.feature056.api.Feature056Api
import dev.luisamartins.focus.feature043.api.Feature043Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature056Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature043Api.describe(),
        )
        return Feature056Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
