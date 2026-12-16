package dev.luisamartins.focus.feature068.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-068, consumed by its impl, test and sample modules. */
object Feature068Api {
    const val ID: String = "feature-068"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
