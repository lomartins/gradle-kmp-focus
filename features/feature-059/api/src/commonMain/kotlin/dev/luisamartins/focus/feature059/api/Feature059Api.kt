package dev.luisamartins.focus.feature059.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-059, consumed by its impl, test and sample modules. */
object Feature059Api {
    const val ID: String = "feature-059"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
