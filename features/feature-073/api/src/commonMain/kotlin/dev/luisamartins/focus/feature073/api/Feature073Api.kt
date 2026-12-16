package dev.luisamartins.focus.feature073.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-073, consumed by its impl, test and sample modules. */
object Feature073Api {
    const val ID: String = "feature-073"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
