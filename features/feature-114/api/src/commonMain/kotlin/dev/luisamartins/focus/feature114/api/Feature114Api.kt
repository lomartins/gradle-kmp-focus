package dev.luisamartins.focus.feature114.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-114, consumed by its impl, test and sample modules. */
object Feature114Api {
    const val ID: String = "feature-114"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
