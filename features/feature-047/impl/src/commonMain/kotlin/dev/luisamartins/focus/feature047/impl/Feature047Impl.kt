package dev.luisamartins.focus.feature047.impl

import dev.luisamartins.focus.feature047.api.Feature047Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature047Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature047Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
