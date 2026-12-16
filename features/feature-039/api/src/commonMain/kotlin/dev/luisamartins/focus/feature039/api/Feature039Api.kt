package dev.luisamartins.focus.feature039.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-039, consumed by its impl, test and sample modules. */
object Feature039Api {
    const val ID: String = "feature-039"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
