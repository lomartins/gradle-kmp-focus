package dev.luisamartins.focus.feature012.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-012, consumed by its impl, test and sample modules. */
object Feature012Api {
    const val ID: String = "feature-012"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
