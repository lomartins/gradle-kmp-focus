package dev.luisamartins.focus.feature099.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-099, consumed by its impl, test and sample modules. */
object Feature099Api {
    const val ID: String = "feature-099"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
