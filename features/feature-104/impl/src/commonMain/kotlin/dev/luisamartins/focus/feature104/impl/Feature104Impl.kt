package dev.luisamartins.focus.feature104.impl

import dev.luisamartins.focus.feature104.api.Feature104Api
import dev.luisamartins.focus.feature061.api.Feature061Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature104Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature061Api.describe(),
        )
        return Feature104Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
