package dev.luisamartins.focus.feature007.impl

import dev.luisamartins.focus.feature007.api.Feature007Api
import dev.luisamartins.focus.feature002.api.Feature002Api
import dev.luisamartins.focus.feature005.api.Feature005Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature007Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature002Api.describe(),
            Feature005Api.describe(),
        )
        return Feature007Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
