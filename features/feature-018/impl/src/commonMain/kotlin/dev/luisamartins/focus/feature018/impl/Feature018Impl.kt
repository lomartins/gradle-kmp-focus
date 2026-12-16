package dev.luisamartins.focus.feature018.impl

import dev.luisamartins.focus.feature018.api.Feature018Api
import dev.luisamartins.focus.feature001.api.Feature001Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature018Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature001Api.describe(),
        )
        return Feature018Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
