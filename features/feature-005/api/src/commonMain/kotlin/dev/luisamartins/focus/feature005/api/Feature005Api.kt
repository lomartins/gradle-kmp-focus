package dev.luisamartins.focus.feature005.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-005, consumed by its impl, test and sample modules. */
object Feature005Api {
    const val ID: String = "feature-005"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
