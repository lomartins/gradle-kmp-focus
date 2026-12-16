package dev.luisamartins.focus.feature003.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-003, consumed by its impl, test and sample modules. */
object Feature003Api {
    const val ID: String = "feature-003"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
