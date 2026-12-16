package dev.luisamartins.focus.feature023.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-023, consumed by its impl, test and sample modules. */
object Feature023Api {
    const val ID: String = "feature-023"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
