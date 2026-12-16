package dev.luisamartins.focus.feature076.impl

import dev.luisamartins.focus.feature076.api.Feature076Api
import dev.luisamartins.focus.feature050.api.Feature050Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature076Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature050Api.describe(),
        )
        return Feature076Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
