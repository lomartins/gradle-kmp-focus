package dev.luisamartins.focus.feature119.impl

import dev.luisamartins.focus.feature119.api.Feature119Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature119Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature119Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
