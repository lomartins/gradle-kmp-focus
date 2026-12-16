package dev.luisamartins.focus.feature122.impl

import dev.luisamartins.focus.feature122.api.Feature122Api
import dev.luisamartins.focus.feature119.api.Feature119Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature122Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature119Api.describe(),
        )
        return Feature122Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
