package dev.luisamartins.focus.feature001.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-001, consumed by its impl, test and sample modules. */
object Feature001Api {
    const val ID: String = "feature-001"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
