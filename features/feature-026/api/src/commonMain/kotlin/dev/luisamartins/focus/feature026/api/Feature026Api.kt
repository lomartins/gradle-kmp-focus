package dev.luisamartins.focus.feature026.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-026, consumed by its impl, test and sample modules. */
object Feature026Api {
    const val ID: String = "feature-026"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
