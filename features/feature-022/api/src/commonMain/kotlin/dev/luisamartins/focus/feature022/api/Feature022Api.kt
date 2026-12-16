package dev.luisamartins.focus.feature022.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-022, consumed by its impl, test and sample modules. */
object Feature022Api {
    const val ID: String = "feature-022"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
