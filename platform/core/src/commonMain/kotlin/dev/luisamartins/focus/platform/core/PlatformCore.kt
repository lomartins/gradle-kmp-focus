package dev.luisamartins.focus.platform.core

/** Resolved by each Kotlin Multiplatform target; proves the common source set is real. */
expect fun platformCoreTag(): String

object PlatformCore {
    const val ID: String = "platform-core"

    fun tag(): String = ID + "@" + platformCoreTag()
}
