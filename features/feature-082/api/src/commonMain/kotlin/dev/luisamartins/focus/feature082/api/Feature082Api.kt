package dev.luisamartins.focus.feature082.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-082, consumed by its impl, test and sample modules. */
object Feature082Api {
    const val ID: String = "feature-082"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
