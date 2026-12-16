package dev.luisamartins.focus.feature110.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-110, consumed by its impl, test and sample modules. */
object Feature110Api {
    const val ID: String = "feature-110"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
