package dev.luisamartins.focus.feature109.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-109, consumed by its impl, test and sample modules. */
object Feature109Api {
    const val ID: String = "feature-109"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
