package dev.luisamartins.focus.feature060.impl

import dev.luisamartins.focus.feature060.api.Feature060Api
import dev.luisamartins.focus.feature004.api.Feature004Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature060Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature004Api.describe(),
        )
        return Feature060Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
