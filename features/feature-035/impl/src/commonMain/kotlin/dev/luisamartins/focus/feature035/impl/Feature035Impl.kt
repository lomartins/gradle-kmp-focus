package dev.luisamartins.focus.feature035.impl

import dev.luisamartins.focus.feature035.api.Feature035Api
import dev.luisamartins.focus.feature032.api.Feature032Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature035Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature032Api.describe(),
        )
        return Feature035Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
