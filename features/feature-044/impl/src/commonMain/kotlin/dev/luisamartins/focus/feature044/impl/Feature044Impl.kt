package dev.luisamartins.focus.feature044.impl

import dev.luisamartins.focus.feature044.api.Feature044Api
import dev.luisamartins.focus.feature007.api.Feature007Api
import dev.luisamartins.focus.feature029.api.Feature029Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature044Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature007Api.describe(),
            Feature029Api.describe(),
        )
        return Feature044Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
