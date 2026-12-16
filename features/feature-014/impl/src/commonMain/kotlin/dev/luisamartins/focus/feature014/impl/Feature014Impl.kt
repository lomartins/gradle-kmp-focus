package dev.luisamartins.focus.feature014.impl

import dev.luisamartins.focus.feature014.api.Feature014Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature014Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature014Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
