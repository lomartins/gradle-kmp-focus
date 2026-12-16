package dev.luisamartins.focus.feature093.impl

import dev.luisamartins.focus.feature093.api.Feature093Api
import dev.luisamartins.focus.feature053.api.Feature053Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature093Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature053Api.describe(),
        )
        return Feature093Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
