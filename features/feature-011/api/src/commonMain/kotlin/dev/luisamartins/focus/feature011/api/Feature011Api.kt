package dev.luisamartins.focus.feature011.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-011, consumed by its impl, test and sample modules. */
object Feature011Api {
    const val ID: String = "feature-011"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
