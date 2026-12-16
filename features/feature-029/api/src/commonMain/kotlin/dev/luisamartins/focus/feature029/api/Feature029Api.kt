package dev.luisamartins.focus.feature029.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-029, consumed by its impl, test and sample modules. */
object Feature029Api {
    const val ID: String = "feature-029"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
