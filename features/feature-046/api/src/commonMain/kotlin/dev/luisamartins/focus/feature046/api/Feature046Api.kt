package dev.luisamartins.focus.feature046.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-046, consumed by its impl, test and sample modules. */
object Feature046Api {
    const val ID: String = "feature-046"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
