package dev.luisamartins.focus.feature021.impl

import dev.luisamartins.focus.feature021.api.Feature021Api
import dev.luisamartins.focus.feature005.api.Feature005Api
import dev.luisamartins.focus.feature019.api.Feature019Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature021Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature005Api.describe(),
            Feature019Api.describe(),
        )
        return Feature021Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
