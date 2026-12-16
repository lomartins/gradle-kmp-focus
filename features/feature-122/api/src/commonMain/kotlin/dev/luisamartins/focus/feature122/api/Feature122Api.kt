package dev.luisamartins.focus.feature122.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-122, consumed by its impl, test and sample modules. */
object Feature122Api {
    const val ID: String = "feature-122"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
