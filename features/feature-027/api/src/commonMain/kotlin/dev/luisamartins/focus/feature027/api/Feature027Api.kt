package dev.luisamartins.focus.feature027.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-027, consumed by its impl, test and sample modules. */
object Feature027Api {
    const val ID: String = "feature-027"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
