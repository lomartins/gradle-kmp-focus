package dev.luisamartins.focus.feature066.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-066, consumed by its impl, test and sample modules. */
object Feature066Api {
    const val ID: String = "feature-066"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
