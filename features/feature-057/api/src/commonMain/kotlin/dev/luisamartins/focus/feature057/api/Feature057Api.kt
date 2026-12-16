package dev.luisamartins.focus.feature057.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-057, consumed by its impl, test and sample modules. */
object Feature057Api {
    const val ID: String = "feature-057"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
