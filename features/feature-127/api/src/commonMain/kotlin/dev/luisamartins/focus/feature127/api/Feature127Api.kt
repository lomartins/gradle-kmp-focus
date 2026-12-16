package dev.luisamartins.focus.feature127.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-127, consumed by its impl, test and sample modules. */
object Feature127Api {
    const val ID: String = "feature-127"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
