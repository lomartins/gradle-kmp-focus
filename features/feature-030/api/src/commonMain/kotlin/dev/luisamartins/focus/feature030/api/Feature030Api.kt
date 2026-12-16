package dev.luisamartins.focus.feature030.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-030, consumed by its impl, test and sample modules. */
object Feature030Api {
    const val ID: String = "feature-030"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
