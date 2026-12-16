package dev.luisamartins.focus.feature114.impl

import dev.luisamartins.focus.feature114.api.Feature114Api
import dev.luisamartins.focus.feature023.api.Feature023Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature114Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature023Api.describe(),
        )
        return Feature114Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
