package dev.luisamartins.focus.feature031.impl

import dev.luisamartins.focus.feature031.api.Feature031Api
import dev.luisamartins.focus.feature005.api.Feature005Api
import dev.luisamartins.focus.feature021.api.Feature021Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature031Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature005Api.describe(),
            Feature021Api.describe(),
        )
        return Feature031Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
