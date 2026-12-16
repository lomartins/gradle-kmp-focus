package dev.luisamartins.focus.feature121.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-121, consumed by its impl, test and sample modules. */
object Feature121Api {
    const val ID: String = "feature-121"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
