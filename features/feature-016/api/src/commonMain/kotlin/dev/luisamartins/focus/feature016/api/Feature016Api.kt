package dev.luisamartins.focus.feature016.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-016, consumed by its impl, test and sample modules. */
object Feature016Api {
    const val ID: String = "feature-016"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
