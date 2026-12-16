package dev.luisamartins.focus.feature110.impl

import dev.luisamartins.focus.feature110.api.Feature110Api
import dev.luisamartins.focus.feature024.api.Feature024Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature110Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature024Api.describe(),
        )
        return Feature110Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
