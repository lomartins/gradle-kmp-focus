package dev.luisamartins.focus.feature044.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-044, consumed by its impl, test and sample modules. */
object Feature044Api {
    const val ID: String = "feature-044"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
