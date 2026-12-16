package dev.luisamartins.focus.feature095.impl

import dev.luisamartins.focus.feature095.api.Feature095Api
import dev.luisamartins.focus.feature090.api.Feature090Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature095Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature090Api.describe(),
        )
        return Feature095Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
