package dev.luisamartins.focus.feature115.impl

import dev.luisamartins.focus.feature115.api.Feature115Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature115Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature115Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
