package dev.luisamartins.focus.feature091.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-091, consumed by its impl, test and sample modules. */
object Feature091Api {
    const val ID: String = "feature-091"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
