package dev.luisamartins.focus.feature124.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-124, consumed by its impl, test and sample modules. */
object Feature124Api {
    const val ID: String = "feature-124"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
