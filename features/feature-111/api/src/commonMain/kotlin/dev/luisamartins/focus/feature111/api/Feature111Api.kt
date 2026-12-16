package dev.luisamartins.focus.feature111.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-111, consumed by its impl, test and sample modules. */
object Feature111Api {
    const val ID: String = "feature-111"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
