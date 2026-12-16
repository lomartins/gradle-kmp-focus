package dev.luisamartins.focus.feature117.impl

import dev.luisamartins.focus.feature117.api.Feature117Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature117Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature117Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
