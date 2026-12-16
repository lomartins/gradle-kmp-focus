package dev.luisamartins.focus.feature006.impl

import dev.luisamartins.focus.feature006.api.Feature006Api
import dev.luisamartins.focus.feature002.api.Feature002Api
import dev.luisamartins.focus.feature004.api.Feature004Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature006Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature002Api.describe(),
            Feature004Api.describe(),
        )
        return Feature006Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
