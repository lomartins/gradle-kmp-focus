package dev.luisamartins.focus.feature107.impl

import dev.luisamartins.focus.feature107.api.Feature107Api
import dev.luisamartins.focus.feature006.api.Feature006Api
import dev.luisamartins.focus.feature021.api.Feature021Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature107Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature006Api.describe(),
            Feature021Api.describe(),
        )
        return Feature107Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
