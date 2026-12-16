package dev.luisamartins.focus.feature041.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-041, consumed by its impl, test and sample modules. */
object Feature041Api {
    const val ID: String = "feature-041"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
