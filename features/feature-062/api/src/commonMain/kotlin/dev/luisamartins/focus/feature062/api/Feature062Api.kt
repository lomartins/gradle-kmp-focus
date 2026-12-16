package dev.luisamartins.focus.feature062.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-062, consumed by its impl, test and sample modules. */
object Feature062Api {
    const val ID: String = "feature-062"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
