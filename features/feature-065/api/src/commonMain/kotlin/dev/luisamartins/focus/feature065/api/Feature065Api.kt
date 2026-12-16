package dev.luisamartins.focus.feature065.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-065, consumed by its impl, test and sample modules. */
object Feature065Api {
    const val ID: String = "feature-065"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
