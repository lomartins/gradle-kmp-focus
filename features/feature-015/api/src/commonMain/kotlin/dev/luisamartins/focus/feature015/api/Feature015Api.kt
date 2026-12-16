package dev.luisamartins.focus.feature015.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-015, consumed by its impl, test and sample modules. */
object Feature015Api {
    const val ID: String = "feature-015"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
