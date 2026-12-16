package dev.luisamartins.focus.feature020.impl

import dev.luisamartins.focus.feature020.api.Feature020Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature020Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature020Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
