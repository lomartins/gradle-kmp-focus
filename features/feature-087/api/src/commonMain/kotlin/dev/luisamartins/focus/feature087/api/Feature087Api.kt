package dev.luisamartins.focus.feature087.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-087, consumed by its impl, test and sample modules. */
object Feature087Api {
    const val ID: String = "feature-087"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
