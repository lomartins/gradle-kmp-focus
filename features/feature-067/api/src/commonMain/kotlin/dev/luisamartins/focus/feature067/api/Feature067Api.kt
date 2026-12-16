package dev.luisamartins.focus.feature067.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-067, consumed by its impl, test and sample modules. */
object Feature067Api {
    const val ID: String = "feature-067"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
