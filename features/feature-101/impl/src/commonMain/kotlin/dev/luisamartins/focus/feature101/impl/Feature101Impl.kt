package dev.luisamartins.focus.feature101.impl

import dev.luisamartins.focus.feature101.api.Feature101Api
import dev.luisamartins.focus.feature036.api.Feature036Api
import dev.luisamartins.focus.feature053.api.Feature053Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature101Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature036Api.describe(),
            Feature053Api.describe(),
        )
        return Feature101Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
