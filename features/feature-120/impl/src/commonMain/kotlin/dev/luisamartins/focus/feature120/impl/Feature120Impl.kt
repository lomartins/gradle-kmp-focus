package dev.luisamartins.focus.feature120.impl

import dev.luisamartins.focus.feature120.api.Feature120Api
import dev.luisamartins.focus.feature004.api.Feature004Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature120Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature004Api.describe(),
        )
        return Feature120Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
