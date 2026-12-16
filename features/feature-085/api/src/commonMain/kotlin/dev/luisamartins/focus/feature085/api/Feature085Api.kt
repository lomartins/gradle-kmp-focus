package dev.luisamartins.focus.feature085.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-085, consumed by its impl, test and sample modules. */
object Feature085Api {
    const val ID: String = "feature-085"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
