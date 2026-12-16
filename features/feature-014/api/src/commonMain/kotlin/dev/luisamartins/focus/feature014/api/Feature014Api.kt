package dev.luisamartins.focus.feature014.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-014, consumed by its impl, test and sample modules. */
object Feature014Api {
    const val ID: String = "feature-014"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
