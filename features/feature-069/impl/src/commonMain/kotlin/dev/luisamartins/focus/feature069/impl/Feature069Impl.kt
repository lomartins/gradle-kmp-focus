package dev.luisamartins.focus.feature069.impl

import dev.luisamartins.focus.feature069.api.Feature069Api
import dev.luisamartins.focus.feature068.api.Feature068Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature069Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature068Api.describe(),
        )
        return Feature069Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
