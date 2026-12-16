package dev.luisamartins.focus.feature071.impl

import dev.luisamartins.focus.feature071.api.Feature071Api
import dev.luisamartins.focus.feature069.api.Feature069Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature071Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature069Api.describe(),
        )
        return Feature071Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
