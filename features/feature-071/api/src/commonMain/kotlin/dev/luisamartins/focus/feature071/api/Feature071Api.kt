package dev.luisamartins.focus.feature071.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-071, consumed by its impl, test and sample modules. */
object Feature071Api {
    const val ID: String = "feature-071"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
