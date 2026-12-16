package dev.luisamartins.focus.feature063.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-063, consumed by its impl, test and sample modules. */
object Feature063Api {
    const val ID: String = "feature-063"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
