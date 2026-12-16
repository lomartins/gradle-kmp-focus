package dev.luisamartins.focus.feature038.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-038, consumed by its impl, test and sample modules. */
object Feature038Api {
    const val ID: String = "feature-038"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
