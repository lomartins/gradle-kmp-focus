package dev.luisamartins.focus.feature011.impl

import dev.luisamartins.focus.feature011.api.Feature011Api
import dev.luisamartins.focus.feature007.api.Feature007Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature011Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature007Api.describe(),
        )
        return Feature011Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
