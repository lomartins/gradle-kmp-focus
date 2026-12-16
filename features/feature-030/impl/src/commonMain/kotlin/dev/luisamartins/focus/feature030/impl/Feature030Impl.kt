package dev.luisamartins.focus.feature030.impl

import dev.luisamartins.focus.feature030.api.Feature030Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature030Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature030Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
