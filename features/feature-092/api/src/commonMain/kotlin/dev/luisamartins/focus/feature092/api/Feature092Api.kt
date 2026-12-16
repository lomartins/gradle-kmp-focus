package dev.luisamartins.focus.feature092.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-092, consumed by its impl, test and sample modules. */
object Feature092Api {
    const val ID: String = "feature-092"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
