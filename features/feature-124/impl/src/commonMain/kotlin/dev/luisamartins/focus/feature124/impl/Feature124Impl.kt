package dev.luisamartins.focus.feature124.impl

import dev.luisamartins.focus.feature124.api.Feature124Api
import dev.luisamartins.focus.feature007.api.Feature007Api
import dev.luisamartins.focus.feature066.api.Feature066Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature124Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature007Api.describe(),
            Feature066Api.describe(),
        )
        return Feature124Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
