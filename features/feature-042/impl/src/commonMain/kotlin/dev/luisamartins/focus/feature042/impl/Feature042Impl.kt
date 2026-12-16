package dev.luisamartins.focus.feature042.impl

import dev.luisamartins.focus.feature042.api.Feature042Api
import dev.luisamartins.focus.feature008.api.Feature008Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature042Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature008Api.describe(),
        )
        return Feature042Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
