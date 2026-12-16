package dev.luisamartins.focus.feature090.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-090, consumed by its impl, test and sample modules. */
object Feature090Api {
    const val ID: String = "feature-090"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
