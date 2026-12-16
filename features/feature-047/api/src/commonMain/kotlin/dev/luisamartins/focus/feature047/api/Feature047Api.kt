package dev.luisamartins.focus.feature047.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-047, consumed by its impl, test and sample modules. */
object Feature047Api {
    const val ID: String = "feature-047"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
