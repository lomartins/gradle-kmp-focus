package dev.luisamartins.focus.feature118.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-118, consumed by its impl, test and sample modules. */
object Feature118Api {
    const val ID: String = "feature-118"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
