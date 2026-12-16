package dev.luisamartins.focus.feature021.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-021, consumed by its impl, test and sample modules. */
object Feature021Api {
    const val ID: String = "feature-021"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
