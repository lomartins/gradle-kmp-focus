package dev.luisamartins.focus.feature045.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-045, consumed by its impl, test and sample modules. */
object Feature045Api {
    const val ID: String = "feature-045"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
