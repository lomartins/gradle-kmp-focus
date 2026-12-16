package dev.luisamartins.focus.feature061.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-061, consumed by its impl, test and sample modules. */
object Feature061Api {
    const val ID: String = "feature-061"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
