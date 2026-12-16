package dev.luisamartins.focus.feature088.impl

import dev.luisamartins.focus.feature088.api.Feature088Api
import dev.luisamartins.focus.feature025.api.Feature025Api
import dev.luisamartins.focus.feature035.api.Feature035Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature088Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature025Api.describe(),
            Feature035Api.describe(),
        )
        return Feature088Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
