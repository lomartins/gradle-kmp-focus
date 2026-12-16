package dev.luisamartins.focus.feature004.impl

import dev.luisamartins.focus.feature004.api.Feature004Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature004Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature004Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
