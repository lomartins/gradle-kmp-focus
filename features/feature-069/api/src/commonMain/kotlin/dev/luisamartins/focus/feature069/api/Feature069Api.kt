package dev.luisamartins.focus.feature069.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-069, consumed by its impl, test and sample modules. */
object Feature069Api {
    const val ID: String = "feature-069"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
