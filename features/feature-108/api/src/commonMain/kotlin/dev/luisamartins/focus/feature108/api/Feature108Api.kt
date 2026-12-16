package dev.luisamartins.focus.feature108.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-108, consumed by its impl, test and sample modules. */
object Feature108Api {
    const val ID: String = "feature-108"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
