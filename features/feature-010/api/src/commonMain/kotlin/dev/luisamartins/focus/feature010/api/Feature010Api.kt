package dev.luisamartins.focus.feature010.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-010, consumed by its impl, test and sample modules. */
object Feature010Api {
    const val ID: String = "feature-010"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
