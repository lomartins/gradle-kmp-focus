package dev.luisamartins.focus.feature081.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-081, consumed by its impl, test and sample modules. */
object Feature081Api {
    const val ID: String = "feature-081"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
