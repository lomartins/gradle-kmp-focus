package dev.luisamartins.focus.feature083.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-083, consumed by its impl, test and sample modules. */
object Feature083Api {
    const val ID: String = "feature-083"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
