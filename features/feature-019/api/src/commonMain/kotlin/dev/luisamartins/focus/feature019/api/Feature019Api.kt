package dev.luisamartins.focus.feature019.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-019, consumed by its impl, test and sample modules. */
object Feature019Api {
    const val ID: String = "feature-019"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
