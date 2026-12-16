package dev.luisamartins.focus.feature001.impl

import dev.luisamartins.focus.feature001.api.Feature001Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature001Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature001Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
