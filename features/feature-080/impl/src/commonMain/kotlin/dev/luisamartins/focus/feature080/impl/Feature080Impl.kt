package dev.luisamartins.focus.feature080.impl

import dev.luisamartins.focus.feature080.api.Feature080Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature080Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature080Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
