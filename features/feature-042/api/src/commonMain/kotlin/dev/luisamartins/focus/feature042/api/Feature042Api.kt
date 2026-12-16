package dev.luisamartins.focus.feature042.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-042, consumed by its impl, test and sample modules. */
object Feature042Api {
    const val ID: String = "feature-042"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
