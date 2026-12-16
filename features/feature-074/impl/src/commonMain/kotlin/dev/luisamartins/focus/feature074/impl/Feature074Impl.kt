package dev.luisamartins.focus.feature074.impl

import dev.luisamartins.focus.feature074.api.Feature074Api
import dev.luisamartins.focus.feature021.api.Feature021Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature074Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature021Api.describe(),
        )
        return Feature074Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
