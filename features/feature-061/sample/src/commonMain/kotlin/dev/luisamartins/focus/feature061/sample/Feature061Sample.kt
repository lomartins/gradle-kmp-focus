package dev.luisamartins.focus.feature061.sample

import dev.luisamartins.focus.feature061.impl.Feature061Impl

expect fun samplePlatformTag(): String

object Feature061Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature061Impl.run()
}
