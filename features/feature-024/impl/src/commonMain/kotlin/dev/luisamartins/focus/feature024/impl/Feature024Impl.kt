package dev.luisamartins.focus.feature024.impl

import dev.luisamartins.focus.feature024.api.Feature024Api
import dev.luisamartins.focus.feature005.api.Feature005Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature024Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature005Api.describe(),
        )
        return Feature024Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
