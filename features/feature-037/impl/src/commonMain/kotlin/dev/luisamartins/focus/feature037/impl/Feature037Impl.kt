package dev.luisamartins.focus.feature037.impl

import dev.luisamartins.focus.feature037.api.Feature037Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature037Impl {
    fun run(): String {
        val crossFeature = emptyList<String>()
        return Feature037Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
