package dev.luisamartins.focus.feature009.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-009, consumed by its impl, test and sample modules. */
object Feature009Api {
    const val ID: String = "feature-009"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
