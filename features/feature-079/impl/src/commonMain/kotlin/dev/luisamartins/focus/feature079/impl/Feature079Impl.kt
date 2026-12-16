package dev.luisamartins.focus.feature079.impl

import dev.luisamartins.focus.feature079.api.Feature079Api
import dev.luisamartins.focus.feature013.api.Feature013Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature079Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature013Api.describe(),
        )
        return Feature079Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
