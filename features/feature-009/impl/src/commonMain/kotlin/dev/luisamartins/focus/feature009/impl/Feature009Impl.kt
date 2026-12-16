package dev.luisamartins.focus.feature009.impl

import dev.luisamartins.focus.feature009.api.Feature009Api
import dev.luisamartins.focus.feature002.api.Feature002Api
import dev.luisamartins.focus.feature006.api.Feature006Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature009Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature002Api.describe(),
            Feature006Api.describe(),
        )
        return Feature009Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
