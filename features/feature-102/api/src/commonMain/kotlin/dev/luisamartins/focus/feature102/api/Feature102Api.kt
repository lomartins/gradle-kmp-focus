package dev.luisamartins.focus.feature102.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-102, consumed by its impl, test and sample modules. */
object Feature102Api {
    const val ID: String = "feature-102"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
