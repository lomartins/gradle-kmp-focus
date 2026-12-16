package dev.luisamartins.focus.feature067.impl

import dev.luisamartins.focus.feature067.api.Feature067Api
import dev.luisamartins.focus.feature005.api.Feature005Api
import dev.luisamartins.focus.feature045.api.Feature045Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature067Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature005Api.describe(),
            Feature045Api.describe(),
        )
        return Feature067Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
