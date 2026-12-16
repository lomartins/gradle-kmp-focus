package dev.luisamartins.focus.feature026.sample

import dev.luisamartins.focus.feature026.impl.Feature026Impl

expect fun samplePlatformTag(): String

object Feature026Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature026Impl.run()
}
