package dev.luisamartins.focus.feature112.impl

import dev.luisamartins.focus.feature112.api.Feature112Api
import dev.luisamartins.focus.feature020.api.Feature020Api
import dev.luisamartins.focus.feature111.api.Feature111Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature112Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature020Api.describe(),
            Feature111Api.describe(),
        )
        return Feature112Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
