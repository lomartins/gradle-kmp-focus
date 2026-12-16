package dev.luisamartins.focus.feature099.impl

import dev.luisamartins.focus.feature099.api.Feature099Api
import dev.luisamartins.focus.feature055.api.Feature055Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature099Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature055Api.describe(),
        )
        return Feature099Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
