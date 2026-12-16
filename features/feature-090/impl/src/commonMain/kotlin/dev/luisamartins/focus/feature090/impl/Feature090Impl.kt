package dev.luisamartins.focus.feature090.impl

import dev.luisamartins.focus.feature090.api.Feature090Api
import dev.luisamartins.focus.feature058.api.Feature058Api
import dev.luisamartins.focus.feature076.api.Feature076Api

expect fun implPlatformTag(): String

/**
 * Depends on its own api through `api` and on other features' api modules through
 * `implementation`, so those types stay invisible to downstream consumers.
 */
object Feature090Impl {
    fun run(): String {
        val crossFeature = listOf(
            Feature058Api.describe(),
            Feature076Api.describe(),
        )
        return Feature090Api.describe() + "|impl@" + implPlatformTag() +
            "|deps=" + crossFeature.joinToString(";")
    }
}
