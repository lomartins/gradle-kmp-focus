package dev.luisamartins.focus.feature041.impl

import dev.luisamartins.focus.feature041.api.Feature041Api
import dev.luisamartins.focus.feature004.api.Feature004Api
import dev.luisamartins.focus.feature030.api.Feature030Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature041Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature004Api.describe(),
            Feature030Api.describe(),
        )
        return Feature041Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
