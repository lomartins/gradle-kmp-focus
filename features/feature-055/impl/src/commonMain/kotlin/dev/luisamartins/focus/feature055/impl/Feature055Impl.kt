package dev.luisamartins.focus.feature055.impl

import dev.luisamartins.focus.feature055.api.Feature055Api
import dev.luisamartins.focus.feature015.api.Feature015Api
import dev.luisamartins.focus.feature039.api.Feature039Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature055Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature015Api.describe(),
            Feature039Api.describe(),
        )
        return Feature055Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
