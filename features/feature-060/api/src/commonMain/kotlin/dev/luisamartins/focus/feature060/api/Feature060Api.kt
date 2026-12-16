package dev.luisamartins.focus.feature060.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-060, consumed by its impl, test and sample modules. */
object Feature060Api {
    const val ID: String = "feature-060"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
