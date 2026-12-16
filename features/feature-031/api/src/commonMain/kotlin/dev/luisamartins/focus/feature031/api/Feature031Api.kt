package dev.luisamartins.focus.feature031.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-031, consumed by its impl, test and sample modules. */
object Feature031Api {
    const val ID: String = "feature-031"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
