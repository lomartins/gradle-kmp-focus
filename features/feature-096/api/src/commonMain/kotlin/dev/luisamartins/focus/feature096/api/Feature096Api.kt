package dev.luisamartins.focus.feature096.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-096, consumed by its impl, test and sample modules. */
object Feature096Api {
    const val ID: String = "feature-096"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
