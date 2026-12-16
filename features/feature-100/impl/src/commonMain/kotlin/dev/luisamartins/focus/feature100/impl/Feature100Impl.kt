package dev.luisamartins.focus.feature100.impl

import dev.luisamartins.focus.feature100.api.Feature100Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature100Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature100Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
