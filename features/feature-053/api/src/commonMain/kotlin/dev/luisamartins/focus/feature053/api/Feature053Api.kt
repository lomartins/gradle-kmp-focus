package dev.luisamartins.focus.feature053.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-053, consumed by its impl, test and sample modules. */
object Feature053Api {
    const val ID: String = "feature-053"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
