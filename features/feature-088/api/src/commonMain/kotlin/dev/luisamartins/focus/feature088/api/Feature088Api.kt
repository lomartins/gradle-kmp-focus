package dev.luisamartins.focus.feature088.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-088, consumed by its impl, test and sample modules. */
object Feature088Api {
    const val ID: String = "feature-088"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
