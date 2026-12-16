package dev.luisamartins.focus.feature106.impl

import dev.luisamartins.focus.feature106.api.Feature106Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature106Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature106Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
