package dev.luisamartins.focus.feature015.impl

import dev.luisamartins.focus.feature015.api.Feature015Api
import dev.luisamartins.focus.feature003.api.Feature003Api
import dev.luisamartins.focus.feature009.api.Feature009Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature015Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature003Api.describe(),
            Feature009Api.describe(),
        )
        return Feature015Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
