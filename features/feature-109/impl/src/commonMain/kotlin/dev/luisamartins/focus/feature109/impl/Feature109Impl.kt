package dev.luisamartins.focus.feature109.impl

import dev.luisamartins.focus.feature109.api.Feature109Api
import dev.luisamartins.focus.feature029.api.Feature029Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature109Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature029Api.describe(),
        )
        return Feature109Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
