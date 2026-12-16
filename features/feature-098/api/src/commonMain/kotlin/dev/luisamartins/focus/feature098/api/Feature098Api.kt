package dev.luisamartins.focus.feature098.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-098, consumed by its impl, test and sample modules. */
object Feature098Api {
    const val ID: String = "feature-098"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
