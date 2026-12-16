package dev.luisamartins.focus.feature039.impl

import dev.luisamartins.focus.feature039.api.Feature039Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature039Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature039Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
