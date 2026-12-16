package dev.luisamartins.focus.feature013.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-013, consumed by its impl, test and sample modules. */
object Feature013Api {
    const val ID: String = "feature-013"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
