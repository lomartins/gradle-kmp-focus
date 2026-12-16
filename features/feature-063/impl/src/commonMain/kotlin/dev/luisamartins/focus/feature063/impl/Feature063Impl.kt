package dev.luisamartins.focus.feature063.impl

import dev.luisamartins.focus.feature063.api.Feature063Api
import dev.luisamartins.focus.feature046.api.Feature046Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature063Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature046Api.describe(),
        )
        return Feature063Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
