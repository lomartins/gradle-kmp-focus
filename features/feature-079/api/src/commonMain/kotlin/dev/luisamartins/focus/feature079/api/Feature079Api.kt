package dev.luisamartins.focus.feature079.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-079, consumed by its impl, test and sample modules. */
object Feature079Api {
    const val ID: String = "feature-079"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
