package dev.luisamartins.focus.feature106.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-106, consumed by its impl, test and sample modules. */
object Feature106Api {
    const val ID: String = "feature-106"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
