package dev.luisamartins.focus.feature080.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-080, consumed by its impl, test and sample modules. */
object Feature080Api {
    const val ID: String = "feature-080"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
