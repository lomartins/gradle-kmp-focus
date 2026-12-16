package dev.luisamartins.focus.feature070.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-070, consumed by its impl, test and sample modules. */
object Feature070Api {
    const val ID: String = "feature-070"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
