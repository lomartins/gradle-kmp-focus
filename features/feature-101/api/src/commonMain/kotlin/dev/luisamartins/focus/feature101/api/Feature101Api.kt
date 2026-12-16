package dev.luisamartins.focus.feature101.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-101, consumed by its impl, test and sample modules. */
object Feature101Api {
    const val ID: String = "feature-101"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
