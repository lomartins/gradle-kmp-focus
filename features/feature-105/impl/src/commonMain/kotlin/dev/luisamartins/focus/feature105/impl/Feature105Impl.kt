package dev.luisamartins.focus.feature105.impl

import dev.luisamartins.focus.feature105.api.Feature105Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature105Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature105Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
