package dev.luisamartins.focus.feature094.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-094, consumed by its impl, test and sample modules. */
object Feature094Api {
    const val ID: String = "feature-094"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
