package dev.luisamartins.focus.feature034.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-034, consumed by its impl, test and sample modules. */
object Feature034Api {
    const val ID: String = "feature-034"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
