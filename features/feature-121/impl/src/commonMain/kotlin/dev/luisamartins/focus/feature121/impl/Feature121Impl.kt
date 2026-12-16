package dev.luisamartins.focus.feature121.impl

import dev.luisamartins.focus.feature121.api.Feature121Api
import dev.luisamartins.focus.feature059.api.Feature059Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature121Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature059Api.describe(),
        )
        return Feature121Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
