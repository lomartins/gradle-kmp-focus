package dev.luisamartins.focus.feature032.impl

import dev.luisamartins.focus.feature032.api.Feature032Api
import dev.luisamartins.focus.feature014.api.Feature014Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature032Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature014Api.describe(),
        )
        return Feature032Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
