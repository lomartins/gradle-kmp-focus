package dev.luisamartins.focus.feature097.impl

import dev.luisamartins.focus.feature097.api.Feature097Api
import dev.luisamartins.focus.feature009.api.Feature009Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature097Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature009Api.describe(),
        )
        return Feature097Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
