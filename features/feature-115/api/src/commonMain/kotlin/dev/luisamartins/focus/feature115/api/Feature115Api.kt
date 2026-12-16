package dev.luisamartins.focus.feature115.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-115, consumed by its impl, test and sample modules. */
object Feature115Api {
    const val ID: String = "feature-115"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
