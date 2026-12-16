package dev.luisamartins.focus.feature096.impl

import dev.luisamartins.focus.feature096.api.Feature096Api
import dev.luisamartins.focus.feature006.api.Feature006Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature096Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature006Api.describe(),
        )
        return Feature096Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
