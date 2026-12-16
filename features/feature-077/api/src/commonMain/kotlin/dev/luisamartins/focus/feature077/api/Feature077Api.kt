package dev.luisamartins.focus.feature077.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-077, consumed by its impl, test and sample modules. */
object Feature077Api {
    const val ID: String = "feature-077"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
