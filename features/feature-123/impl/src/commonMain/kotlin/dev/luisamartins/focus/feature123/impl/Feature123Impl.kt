package dev.luisamartins.focus.feature123.impl

import dev.luisamartins.focus.feature123.api.Feature123Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature123Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature123Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
