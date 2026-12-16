package dev.luisamartins.focus.feature113.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-113, consumed by its impl, test and sample modules. */
object Feature113Api {
    const val ID: String = "feature-113"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
