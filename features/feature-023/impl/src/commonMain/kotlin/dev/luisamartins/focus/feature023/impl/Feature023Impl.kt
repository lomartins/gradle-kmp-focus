package dev.luisamartins.focus.feature023.impl

import dev.luisamartins.focus.feature023.api.Feature023Api
import dev.luisamartins.focus.feature000.api.Feature000Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature023Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature000Api.describe(),
        )
        return Feature023Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
