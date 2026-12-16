package dev.luisamartins.focus.feature004.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-004, consumed by its impl, test and sample modules. */
object Feature004Api {
    const val ID: String = "feature-004"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
