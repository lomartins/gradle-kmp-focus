package dev.luisamartins.focus.feature089.impl

import dev.luisamartins.focus.feature089.api.Feature089Api
import dev.luisamartins.focus.feature022.api.Feature022Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature089Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature022Api.describe(),
        )
        return Feature089Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
