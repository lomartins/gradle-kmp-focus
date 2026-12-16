package dev.luisamartins.focus.feature093.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-093, consumed by its impl, test and sample modules. */
object Feature093Api {
    const val ID: String = "feature-093"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
