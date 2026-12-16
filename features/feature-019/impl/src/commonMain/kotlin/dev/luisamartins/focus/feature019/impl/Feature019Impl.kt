package dev.luisamartins.focus.feature019.impl

import dev.luisamartins.focus.feature019.api.Feature019Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature019Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature019Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
