package dev.luisamartins.focus.feature126.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-126, consumed by its impl, test and sample modules. */
object Feature126Api {
    const val ID: String = "feature-126"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
