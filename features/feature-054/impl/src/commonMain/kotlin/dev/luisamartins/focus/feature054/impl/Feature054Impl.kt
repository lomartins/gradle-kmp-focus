package dev.luisamartins.focus.feature054.impl

import dev.luisamartins.focus.feature054.api.Feature054Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature054Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature054Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
