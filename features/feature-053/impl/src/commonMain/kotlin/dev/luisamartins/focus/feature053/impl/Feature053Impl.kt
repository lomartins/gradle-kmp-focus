package dev.luisamartins.focus.feature053.impl

import dev.luisamartins.focus.feature053.api.Feature053Api
import dev.luisamartins.focus.feature005.api.Feature005Api
import dev.luisamartins.focus.feature037.api.Feature037Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature053Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature005Api.describe(),
            Feature037Api.describe(),
        )
        return Feature053Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
