package dev.luisamartins.focus.feature036.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-036, consumed by its impl, test and sample modules. */
object Feature036Api {
    const val ID: String = "feature-036"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
