package dev.luisamartins.focus.feature116.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-116, consumed by its impl, test and sample modules. */
object Feature116Api {
    const val ID: String = "feature-116"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
