package dev.luisamartins.focus.feature102.impl

import dev.luisamartins.focus.feature102.api.Feature102Api
import dev.luisamartins.focus.feature056.api.Feature056Api
import dev.luisamartins.focus.feature095.api.Feature095Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature102Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature056Api.describe(),
            Feature095Api.describe(),
        )
        return Feature102Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
