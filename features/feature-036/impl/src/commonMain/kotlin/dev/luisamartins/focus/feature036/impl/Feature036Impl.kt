package dev.luisamartins.focus.feature036.impl

import dev.luisamartins.focus.feature036.api.Feature036Api
import dev.luisamartins.focus.feature000.api.Feature000Api
import dev.luisamartins.focus.feature017.api.Feature017Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature036Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature000Api.describe(),
            Feature017Api.describe(),
        )
        return Feature036Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
