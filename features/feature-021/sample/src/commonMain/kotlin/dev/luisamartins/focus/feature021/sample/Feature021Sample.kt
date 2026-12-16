package dev.luisamartins.focus.feature021.sample

import dev.luisamartins.focus.feature021.impl.Feature021Impl

expect fun samplePlatformTag(): String

object Feature021Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature021Impl.run()
}
