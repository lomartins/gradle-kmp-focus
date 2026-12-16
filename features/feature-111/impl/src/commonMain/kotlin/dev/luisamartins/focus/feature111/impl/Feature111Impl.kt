package dev.luisamartins.focus.feature111.impl

import dev.luisamartins.focus.feature111.api.Feature111Api
import dev.luisamartins.focus.feature045.api.Feature045Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature111Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature045Api.describe(),
        )
        return Feature111Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
