package dev.luisamartins.focus.feature057.impl

import dev.luisamartins.focus.feature057.api.Feature057Api
import dev.luisamartins.focus.feature012.api.Feature012Api
import dev.luisamartins.focus.feature013.api.Feature013Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature057Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature012Api.describe(),
            Feature013Api.describe(),
        )
        return Feature057Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
