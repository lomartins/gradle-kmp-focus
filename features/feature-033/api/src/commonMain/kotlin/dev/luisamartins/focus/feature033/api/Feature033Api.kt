package dev.luisamartins.focus.feature033.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-033, consumed by its impl, test and sample modules. */
object Feature033Api {
    const val ID: String = "feature-033"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
