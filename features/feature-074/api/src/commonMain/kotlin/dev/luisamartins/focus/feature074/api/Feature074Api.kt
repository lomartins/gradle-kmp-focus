package dev.luisamartins.focus.feature074.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-074, consumed by its impl, test and sample modules. */
object Feature074Api {
    const val ID: String = "feature-074"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
