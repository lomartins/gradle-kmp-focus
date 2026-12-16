package dev.luisamartins.focus.feature072.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-072, consumed by its impl, test and sample modules. */
object Feature072Api {
    const val ID: String = "feature-072"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
