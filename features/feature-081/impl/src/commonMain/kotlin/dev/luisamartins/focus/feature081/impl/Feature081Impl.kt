package dev.luisamartins.focus.feature081.impl

import dev.luisamartins.focus.feature081.api.Feature081Api
import dev.luisamartins.focus.feature008.api.Feature008Api
import dev.luisamartins.focus.feature013.api.Feature013Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature081Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature008Api.describe(),
            Feature013Api.describe(),
        )
        return Feature081Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
