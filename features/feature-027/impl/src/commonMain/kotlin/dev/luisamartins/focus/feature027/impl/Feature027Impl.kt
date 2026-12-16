package dev.luisamartins.focus.feature027.impl

import dev.luisamartins.focus.feature027.api.Feature027Api
import dev.luisamartins.focus.feature012.api.Feature012Api
import dev.luisamartins.focus.feature014.api.Feature014Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature027Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature012Api.describe(),
            Feature014Api.describe(),
        )
        return Feature027Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
