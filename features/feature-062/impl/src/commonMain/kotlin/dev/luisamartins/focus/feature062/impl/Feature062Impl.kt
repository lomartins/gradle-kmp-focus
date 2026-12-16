package dev.luisamartins.focus.feature062.impl

import dev.luisamartins.focus.feature062.api.Feature062Api
import dev.luisamartins.focus.feature038.api.Feature038Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature062Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature038Api.describe(),
        )
        return Feature062Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
