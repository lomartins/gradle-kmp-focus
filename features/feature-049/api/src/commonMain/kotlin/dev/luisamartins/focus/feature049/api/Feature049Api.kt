package dev.luisamartins.focus.feature049.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-049, consumed by its impl, test and sample modules. */
object Feature049Api {
    const val ID: String = "feature-049"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
