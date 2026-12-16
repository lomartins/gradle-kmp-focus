package dev.luisamartins.focus.feature038.impl

import dev.luisamartins.focus.feature038.api.Feature038Api
import dev.luisamartins.focus.feature011.api.Feature011Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature038Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature011Api.describe(),
        )
        return Feature038Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
