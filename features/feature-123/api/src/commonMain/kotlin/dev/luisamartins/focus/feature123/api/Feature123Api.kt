package dev.luisamartins.focus.feature123.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-123, consumed by its impl, test and sample modules. */
object Feature123Api {
    const val ID: String = "feature-123"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
