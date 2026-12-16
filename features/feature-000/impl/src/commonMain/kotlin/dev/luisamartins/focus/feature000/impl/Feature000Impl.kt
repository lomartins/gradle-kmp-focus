package dev.luisamartins.focus.feature000.impl

import dev.luisamartins.focus.feature000.api.Feature000Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature000Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature000Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
