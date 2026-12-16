package dev.luisamartins.focus.feature052.impl

import dev.luisamartins.focus.feature052.api.Feature052Api
import dev.luisamartins.focus.feature026.api.Feature026Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature052Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature026Api.describe(),
        )
        return Feature052Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
