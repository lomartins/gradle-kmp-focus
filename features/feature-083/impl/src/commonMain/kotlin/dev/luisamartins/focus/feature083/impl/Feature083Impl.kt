package dev.luisamartins.focus.feature083.impl

import dev.luisamartins.focus.feature083.api.Feature083Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature083Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature083Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
