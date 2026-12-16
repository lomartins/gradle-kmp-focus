package dev.luisamartins.focus.feature043.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-043, consumed by its impl, test and sample modules. */
object Feature043Api {
    const val ID: String = "feature-043"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
