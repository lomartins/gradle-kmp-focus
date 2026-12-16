package dev.luisamartins.focus.feature066.impl

import dev.luisamartins.focus.feature066.api.Feature066Api
import dev.luisamartins.focus.feature058.api.Feature058Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature066Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature058Api.describe(),
        )
        return Feature066Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
