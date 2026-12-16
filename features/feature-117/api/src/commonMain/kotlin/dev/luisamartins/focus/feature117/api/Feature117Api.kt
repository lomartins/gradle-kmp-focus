package dev.luisamartins.focus.feature117.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-117, consumed by its impl, test and sample modules. */
object Feature117Api {
    const val ID: String = "feature-117"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
