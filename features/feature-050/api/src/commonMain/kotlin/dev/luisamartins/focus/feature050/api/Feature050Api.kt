package dev.luisamartins.focus.feature050.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-050, consumed by its impl, test and sample modules. */
object Feature050Api {
    const val ID: String = "feature-050"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
