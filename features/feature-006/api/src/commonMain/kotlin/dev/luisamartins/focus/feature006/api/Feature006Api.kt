package dev.luisamartins.focus.feature006.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-006, consumed by its impl, test and sample modules. */
object Feature006Api {
    const val ID: String = "feature-006"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
