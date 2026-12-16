package dev.luisamartins.focus.feature097.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-097, consumed by its impl, test and sample modules. */
object Feature097Api {
    const val ID: String = "feature-097"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
