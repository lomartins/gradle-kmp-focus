package dev.luisamartins.focus.feature112.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-112, consumed by its impl, test and sample modules. */
object Feature112Api {
    const val ID: String = "feature-112"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
