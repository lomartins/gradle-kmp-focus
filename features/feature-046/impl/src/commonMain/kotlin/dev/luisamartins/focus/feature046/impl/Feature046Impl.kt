package dev.luisamartins.focus.feature046.impl

import dev.luisamartins.focus.feature046.api.Feature046Api
import dev.luisamartins.focus.feature037.api.Feature037Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature046Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature037Api.describe(),
        )
        return Feature046Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
