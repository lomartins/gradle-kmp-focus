package dev.luisamartins.focus.feature073.impl

import dev.luisamartins.focus.feature073.api.Feature073Api
import dev.luisamartins.focus.feature040.api.Feature040Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature073Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature040Api.describe(),
        )
        return Feature073Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
