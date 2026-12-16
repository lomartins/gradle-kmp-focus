package dev.luisamartins.focus.feature037.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-037, consumed by its impl, test and sample modules. */
object Feature037Api {
    const val ID: String = "feature-037"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
