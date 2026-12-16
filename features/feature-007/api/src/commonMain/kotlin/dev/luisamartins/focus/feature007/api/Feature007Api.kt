package dev.luisamartins.focus.feature007.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-007, consumed by its impl, test and sample modules. */
object Feature007Api {
    const val ID: String = "feature-007"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
