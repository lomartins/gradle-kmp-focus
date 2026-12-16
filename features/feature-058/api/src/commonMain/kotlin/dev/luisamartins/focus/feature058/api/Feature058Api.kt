package dev.luisamartins.focus.feature058.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-058, consumed by its impl, test and sample modules. */
object Feature058Api {
    const val ID: String = "feature-058"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
