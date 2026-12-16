package dev.luisamartins.focus.feature068.impl

import dev.luisamartins.focus.feature068.api.Feature068Api
import dev.luisamartins.focus.feature001.api.Feature001Api
import dev.luisamartins.focus.feature038.api.Feature038Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature068Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature001Api.describe(),
            Feature038Api.describe(),
        )
        return Feature068Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
