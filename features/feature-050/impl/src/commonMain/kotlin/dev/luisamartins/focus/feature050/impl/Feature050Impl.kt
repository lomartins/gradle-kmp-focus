package dev.luisamartins.focus.feature050.impl

import dev.luisamartins.focus.feature050.api.Feature050Api
import dev.luisamartins.focus.feature048.api.Feature048Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature050Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature048Api.describe(),
        )
        return Feature050Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
