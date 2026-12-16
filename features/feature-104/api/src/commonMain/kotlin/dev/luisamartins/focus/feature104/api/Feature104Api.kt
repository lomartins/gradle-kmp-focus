package dev.luisamartins.focus.feature104.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-104, consumed by its impl, test and sample modules. */
object Feature104Api {
    const val ID: String = "feature-104"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
