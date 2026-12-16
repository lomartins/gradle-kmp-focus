package dev.luisamartins.focus.feature084.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-084, consumed by its impl, test and sample modules. */
object Feature084Api {
    const val ID: String = "feature-084"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
