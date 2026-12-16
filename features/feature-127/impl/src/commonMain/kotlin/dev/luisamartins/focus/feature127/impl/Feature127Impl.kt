package dev.luisamartins.focus.feature127.impl

import dev.luisamartins.focus.feature127.api.Feature127Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature127Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature127Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
