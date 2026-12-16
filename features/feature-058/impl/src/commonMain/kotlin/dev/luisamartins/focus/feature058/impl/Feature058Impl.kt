package dev.luisamartins.focus.feature058.impl

import dev.luisamartins.focus.feature058.api.Feature058Api
import dev.luisamartins.focus.feature012.api.Feature012Api
import dev.luisamartins.focus.feature043.api.Feature043Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature058Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature012Api.describe(),
            Feature043Api.describe(),
        )
        return Feature058Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
