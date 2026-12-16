package dev.luisamartins.focus.feature077.impl

import dev.luisamartins.focus.feature077.api.Feature077Api
import dev.luisamartins.focus.feature037.api.Feature037Api
import dev.luisamartins.focus.feature042.api.Feature042Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature077Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature037Api.describe(),
            Feature042Api.describe(),
        )
        return Feature077Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
