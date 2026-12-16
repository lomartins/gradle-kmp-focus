package dev.luisamartins.focus.feature040.impl

import dev.luisamartins.focus.feature040.api.Feature040Api
import dev.luisamartins.focus.feature014.api.Feature014Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature040Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature014Api.describe(),
        )
        return Feature040Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
