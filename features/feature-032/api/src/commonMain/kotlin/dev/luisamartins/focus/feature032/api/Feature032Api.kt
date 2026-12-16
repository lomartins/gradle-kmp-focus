package dev.luisamartins.focus.feature032.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-032, consumed by its impl, test and sample modules. */
object Feature032Api {
    const val ID: String = "feature-032"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
