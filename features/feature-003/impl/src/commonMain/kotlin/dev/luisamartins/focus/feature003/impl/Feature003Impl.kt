package dev.luisamartins.focus.feature003.impl

import dev.luisamartins.focus.feature003.api.Feature003Api
import dev.luisamartins.focus.feature000.api.Feature000Api
import dev.luisamartins.focus.feature001.api.Feature001Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature003Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature000Api.describe(),
            Feature001Api.describe(),
        )
        return Feature003Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
