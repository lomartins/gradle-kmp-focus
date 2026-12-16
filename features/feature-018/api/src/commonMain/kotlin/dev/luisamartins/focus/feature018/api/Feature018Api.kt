package dev.luisamartins.focus.feature018.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-018, consumed by its impl, test and sample modules. */
object Feature018Api {
    const val ID: String = "feature-018"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
