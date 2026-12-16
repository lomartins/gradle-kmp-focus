package dev.luisamartins.focus.feature075.impl

import dev.luisamartins.focus.feature075.api.Feature075Api
import dev.luisamartins.focus.feature060.api.Feature060Api
import dev.luisamartins.focus.feature066.api.Feature066Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature075Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature060Api.describe(),
            Feature066Api.describe(),
        )
        return Feature075Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
