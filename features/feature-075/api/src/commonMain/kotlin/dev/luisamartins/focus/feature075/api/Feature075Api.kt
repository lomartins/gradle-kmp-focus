package dev.luisamartins.focus.feature075.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-075, consumed by its impl, test and sample modules. */
object Feature075Api {
    const val ID: String = "feature-075"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
