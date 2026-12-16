package dev.luisamartins.focus.feature076.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-076, consumed by its impl, test and sample modules. */
object Feature076Api {
    const val ID: String = "feature-076"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
