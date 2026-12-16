package dev.luisamartins.focus.feature048.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-048, consumed by its impl, test and sample modules. */
object Feature048Api {
    const val ID: String = "feature-048"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
