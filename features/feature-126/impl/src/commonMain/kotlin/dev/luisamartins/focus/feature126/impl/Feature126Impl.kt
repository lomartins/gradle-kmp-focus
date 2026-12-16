package dev.luisamartins.focus.feature126.impl

import dev.luisamartins.focus.feature126.api.Feature126Api
import dev.luisamartins.focus.feature002.api.Feature002Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature126Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature002Api.describe(),
        )
        return Feature126Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
