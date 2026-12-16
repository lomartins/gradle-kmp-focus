package dev.luisamartins.focus.feature024.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-024, consumed by its impl, test and sample modules. */
object Feature024Api {
    const val ID: String = "feature-024"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
