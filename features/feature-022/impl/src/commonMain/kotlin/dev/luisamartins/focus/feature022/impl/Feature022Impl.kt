package dev.luisamartins.focus.feature022.impl

import dev.luisamartins.focus.feature022.api.Feature022Api
import dev.luisamartins.focus.feature011.api.Feature011Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature022Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature011Api.describe(),
        )
        return Feature022Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
