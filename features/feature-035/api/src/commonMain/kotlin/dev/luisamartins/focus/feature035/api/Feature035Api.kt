package dev.luisamartins.focus.feature035.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-035, consumed by its impl, test and sample modules. */
object Feature035Api {
    const val ID: String = "feature-035"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
