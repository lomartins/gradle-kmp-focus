package dev.luisamartins.focus.feature026.impl

import dev.luisamartins.focus.feature026.api.Feature026Api
import dev.luisamartins.focus.feature005.api.Feature005Api
import dev.luisamartins.focus.feature014.api.Feature014Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature026Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature005Api.describe(),
            Feature014Api.describe(),
        )
        return Feature026Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
