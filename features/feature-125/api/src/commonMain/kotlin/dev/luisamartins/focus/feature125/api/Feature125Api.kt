package dev.luisamartins.focus.feature125.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-125, consumed by its impl, test and sample modules. */
object Feature125Api {
    const val ID: String = "feature-125"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
