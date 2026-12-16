package dev.luisamartins.focus.feature052.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-052, consumed by its impl, test and sample modules. */
object Feature052Api {
    const val ID: String = "feature-052"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
