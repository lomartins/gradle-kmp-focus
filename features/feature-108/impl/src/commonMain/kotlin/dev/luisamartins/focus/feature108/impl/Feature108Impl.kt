package dev.luisamartins.focus.feature108.impl

import dev.luisamartins.focus.feature108.api.Feature108Api
import dev.luisamartins.focus.feature087.api.Feature087Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature108Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature087Api.describe(),
        )
        return Feature108Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
