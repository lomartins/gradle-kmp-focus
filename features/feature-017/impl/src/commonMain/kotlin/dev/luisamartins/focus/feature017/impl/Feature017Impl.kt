package dev.luisamartins.focus.feature017.impl

import dev.luisamartins.focus.feature017.api.Feature017Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature017Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature017Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
