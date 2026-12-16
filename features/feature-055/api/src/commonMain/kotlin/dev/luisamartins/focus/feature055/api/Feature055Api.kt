package dev.luisamartins.focus.feature055.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-055, consumed by its impl, test and sample modules. */
object Feature055Api {
    const val ID: String = "feature-055"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
