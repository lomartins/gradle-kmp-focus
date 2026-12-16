package dev.luisamartins.focus.feature012.impl

import dev.luisamartins.focus.feature012.api.Feature012Api
import dev.luisamartins.focus.feature003.api.Feature003Api
import dev.luisamartins.focus.feature008.api.Feature008Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature012Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature003Api.describe(),
            Feature008Api.describe(),
        )
        return Feature012Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
