package dev.luisamartins.focus.platform

import dev.luisamartins.focus.platform.core.PlatformCore

expect fun platformTag(): String

/**
 * High fan-in hub: every feature api module depends on it, and it re-exports
 * [PlatformCore] through an `api` edge, so focusing one feature must also pull in
 * `:platform-core` transitively.
 */
object PlatformFacade {
    fun tag(): String = "platform@" + platformTag() + "/" + PlatformCore.tag()
}
