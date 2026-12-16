package dev.luisamartins.focus.feature028.impl

import dev.luisamartins.focus.feature028.api.Feature028Api
import dev.luisamartins.focus.feature017.api.Feature017Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature028Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature017Api.describe(),
        )
        return Feature028Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
