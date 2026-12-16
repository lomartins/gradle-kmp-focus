package dev.luisamartins.focus.feature113.impl

import dev.luisamartins.focus.feature113.api.Feature113Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature113Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature113Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
