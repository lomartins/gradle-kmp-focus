package dev.luisamartins.focus.feature064.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-064, consumed by its impl, test and sample modules. */
object Feature064Api {
    const val ID: String = "feature-064"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
