package dev.luisamartins.focus.feature013.impl

import dev.luisamartins.focus.feature013.api.Feature013Api
import dev.luisamartins.focus.feature000.api.Feature000Api
import dev.luisamartins.focus.feature001.api.Feature001Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature013Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature000Api.describe(),
            Feature001Api.describe(),
        )
        return Feature013Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
