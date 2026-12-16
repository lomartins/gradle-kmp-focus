package dev.luisamartins.focus.feature061.impl

import dev.luisamartins.focus.feature061.api.Feature061Api
import dev.luisamartins.focus.feature039.api.Feature039Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature061Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature039Api.describe(),
        )
        return Feature061Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
