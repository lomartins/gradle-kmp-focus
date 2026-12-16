package dev.luisamartins.focus.feature010.impl

import dev.luisamartins.focus.feature010.api.Feature010Api
import dev.luisamartins.focus.feature002.api.Feature002Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature010Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature002Api.describe(),
        )
        return Feature010Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
