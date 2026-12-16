package dev.luisamartins.focus.feature049.impl

import dev.luisamartins.focus.feature049.api.Feature049Api
import dev.luisamartins.focus.feature036.api.Feature036Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature049Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature036Api.describe(),
        )
        return Feature049Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
