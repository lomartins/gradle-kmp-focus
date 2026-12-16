package dev.luisamartins.focus.feature064.impl

import dev.luisamartins.focus.feature064.api.Feature064Api
import dev.luisamartins.focus.feature057.api.Feature057Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature064Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature057Api.describe(),
        )
        return Feature064Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
