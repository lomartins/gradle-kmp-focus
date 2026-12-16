package dev.luisamartins.focus.feature098.impl

import dev.luisamartins.focus.feature098.api.Feature098Api
import dev.luisamartins.focus.feature092.api.Feature092Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature098Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature092Api.describe(),
        )
        return Feature098Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
