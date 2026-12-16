package dev.luisamartins.focus.feature059.impl

import dev.luisamartins.focus.feature059.api.Feature059Api
import dev.luisamartins.focus.feature044.api.Feature044Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature059Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature044Api.describe(),
        )
        return Feature059Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
