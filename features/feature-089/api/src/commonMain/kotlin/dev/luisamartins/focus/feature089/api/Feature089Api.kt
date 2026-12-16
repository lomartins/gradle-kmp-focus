package dev.luisamartins.focus.feature089.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-089, consumed by its impl, test and sample modules. */
object Feature089Api {
    const val ID: String = "feature-089"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
