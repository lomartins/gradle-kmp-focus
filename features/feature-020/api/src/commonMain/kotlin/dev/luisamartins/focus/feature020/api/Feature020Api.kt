package dev.luisamartins.focus.feature020.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-020, consumed by its impl, test and sample modules. */
object Feature020Api {
    const val ID: String = "feature-020"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
