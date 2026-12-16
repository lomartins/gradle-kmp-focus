package dev.luisamartins.focus.feature054.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-054, consumed by its impl, test and sample modules. */
object Feature054Api {
    const val ID: String = "feature-054"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
