package dev.luisamartins.focus.feature091.impl

import dev.luisamartins.focus.feature091.api.Feature091Api
import dev.luisamartins.focus.feature041.api.Feature041Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature091Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature041Api.describe(),
        )
        return Feature091Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
