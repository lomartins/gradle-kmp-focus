package dev.luisamartins.focus.feature002.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-002, consumed by its impl, test and sample modules. */
object Feature002Api {
    const val ID: String = "feature-002"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
