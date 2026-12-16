package dev.luisamartins.focus.feature056.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-056, consumed by its impl, test and sample modules. */
object Feature056Api {
    const val ID: String = "feature-056"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
