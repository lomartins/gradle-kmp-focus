package dev.luisamartins.focus.feature105.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-105, consumed by its impl, test and sample modules. */
object Feature105Api {
    const val ID: String = "feature-105"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
