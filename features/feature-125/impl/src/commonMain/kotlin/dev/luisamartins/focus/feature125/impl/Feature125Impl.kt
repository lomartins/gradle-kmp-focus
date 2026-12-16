package dev.luisamartins.focus.feature125.impl

import dev.luisamartins.focus.feature125.api.Feature125Api
import dev.luisamartins.focus.feature011.api.Feature011Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature125Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature011Api.describe(),
        )
        return Feature125Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
