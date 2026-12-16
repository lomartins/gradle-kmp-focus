package dev.luisamartins.focus.feature107.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-107, consumed by its impl, test and sample modules. */
object Feature107Api {
    const val ID: String = "feature-107"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
