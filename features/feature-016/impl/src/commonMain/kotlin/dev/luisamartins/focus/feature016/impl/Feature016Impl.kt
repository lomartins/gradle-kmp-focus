package dev.luisamartins.focus.feature016.impl

import dev.luisamartins.focus.feature016.api.Feature016Api
import dev.luisamartins.focus.feature012.api.Feature012Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature016Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature012Api.describe(),
        )
        return Feature016Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
