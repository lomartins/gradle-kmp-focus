package dev.luisamartins.focus.feature070.impl

import dev.luisamartins.focus.feature070.api.Feature070Api
import dev.luisamartins.focus.feature062.api.Feature062Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature070Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature062Api.describe(),
        )
        return Feature070Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
