package dev.luisamartins.focus.feature005.impl

import dev.luisamartins.focus.feature005.api.Feature005Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature005Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature005Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
