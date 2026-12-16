package dev.luisamartins.focus.feature103.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-103, consumed by its impl, test and sample modules. */
object Feature103Api {
    const val ID: String = "feature-103"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
