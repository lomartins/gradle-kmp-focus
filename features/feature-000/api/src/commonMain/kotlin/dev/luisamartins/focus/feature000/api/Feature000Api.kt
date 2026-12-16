package dev.luisamartins.focus.feature000.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-000, consumed by its impl, test and sample modules. */
object Feature000Api {
    const val ID: String = "feature-000"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
