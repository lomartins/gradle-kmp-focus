package dev.luisamartins.focus.feature025.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-025, consumed by its impl, test and sample modules. */
object Feature025Api {
    const val ID: String = "feature-025"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
