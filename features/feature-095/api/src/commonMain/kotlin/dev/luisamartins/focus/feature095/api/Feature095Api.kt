package dev.luisamartins.focus.feature095.api

import dev.luisamartins.focus.platform.PlatformFacade

expect fun apiPlatformTag(): String

/** Public surface of feature-095, consumed by its impl, test and sample modules. */
object Feature095Api {
    const val ID: String = "feature-095"

    fun describe(): String = ID + ":api@" + apiPlatformTag() + "+" + PlatformFacade.tag()
}
