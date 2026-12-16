package dev.luisamartins.focus.feature120.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-120, consumed by its impl, test and sample modules. */
object Feature120Api {
    const val ID: String = "feature-120"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
