package dev.luisamartins.focus.feature119.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-119, consumed by its impl, test and sample modules. */
object Feature119Api {
    const val ID: String = "feature-119"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
