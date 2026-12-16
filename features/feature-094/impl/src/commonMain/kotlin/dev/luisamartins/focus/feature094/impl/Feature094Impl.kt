package dev.luisamartins.focus.feature094.impl

import dev.luisamartins.focus.feature094.api.Feature094Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature094Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature094Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
