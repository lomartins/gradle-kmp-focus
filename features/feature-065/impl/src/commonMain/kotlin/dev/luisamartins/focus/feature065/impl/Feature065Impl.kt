package dev.luisamartins.focus.feature065.impl

import dev.luisamartins.focus.feature065.api.Feature065Api
import dev.luisamartins.focus.feature027.api.Feature027Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature065Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature027Api.describe(),
        )
        return Feature065Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
