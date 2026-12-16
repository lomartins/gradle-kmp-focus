package dev.luisamartins.focus.feature028.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-028, consumed by its impl, test and sample modules. */
object Feature028Api {
    const val ID: String = "feature-028"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
