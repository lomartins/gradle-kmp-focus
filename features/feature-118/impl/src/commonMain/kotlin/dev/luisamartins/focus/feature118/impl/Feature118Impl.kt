package dev.luisamartins.focus.feature118.impl

import dev.luisamartins.focus.feature118.api.Feature118Api
import dev.luisamartins.focus.feature088.api.Feature088Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature118Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature088Api.describe(),
        )
        return Feature118Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
