package dev.luisamartins.focus.feature078.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-078, consumed by its impl, test and sample modules. */
object Feature078Api {
    const val ID: String = "feature-078"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
