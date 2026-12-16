package dev.luisamartins.focus.feature087.impl

import dev.luisamartins.focus.feature087.api.Feature087Api
import dev.luisamartins.focus.feature034.api.Feature034Api
import dev.luisamartins.focus.feature063.api.Feature063Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature087Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature034Api.describe(),
            Feature063Api.describe(),
        )
        return Feature087Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
