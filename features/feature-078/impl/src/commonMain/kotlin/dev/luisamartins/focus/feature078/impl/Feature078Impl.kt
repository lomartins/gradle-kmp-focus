package dev.luisamartins.focus.feature078.impl

import dev.luisamartins.focus.feature078.api.Feature078Api
import dev.luisamartins.focus.feature063.api.Feature063Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature078Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature063Api.describe(),
        )
        return Feature078Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
