package dev.luisamartins.focus.feature029.impl

import dev.luisamartins.focus.feature029.api.Feature029Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature029Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature029Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
