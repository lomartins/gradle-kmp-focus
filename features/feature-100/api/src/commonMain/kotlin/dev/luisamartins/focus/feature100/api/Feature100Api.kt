package dev.luisamartins.focus.feature100.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-100, consumed by its impl, test and sample modules. */
object Feature100Api {
    const val ID: String = "feature-100"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
