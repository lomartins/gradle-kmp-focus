package dev.luisamartins.focus.feature086.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-086, consumed by its impl, test and sample modules. */
object Feature086Api {
    const val ID: String = "feature-086"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
