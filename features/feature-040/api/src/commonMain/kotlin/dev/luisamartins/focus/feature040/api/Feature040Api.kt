package dev.luisamartins.focus.feature040.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-040, consumed by its impl, test and sample modules. */
object Feature040Api {
    const val ID: String = "feature-040"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
