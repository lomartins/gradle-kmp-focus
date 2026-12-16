package dev.luisamartins.focus.feature086.impl

import dev.luisamartins.focus.feature086.api.Feature086Api
import dev.luisamartins.focus.feature042.api.Feature042Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature086Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature042Api.describe(),
        )
        return Feature086Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
