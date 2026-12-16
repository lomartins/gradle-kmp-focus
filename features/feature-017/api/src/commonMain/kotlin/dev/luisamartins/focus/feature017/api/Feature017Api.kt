package dev.luisamartins.focus.feature017.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-017, consumed by its impl, test and sample modules. */
object Feature017Api {
    const val ID: String = "feature-017"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
