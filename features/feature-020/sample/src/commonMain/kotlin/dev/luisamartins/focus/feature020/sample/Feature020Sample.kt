package dev.luisamartins.focus.feature020.sample

import dev.luisamartins.focus.feature020.impl.Feature020Impl

expect fun samplePlatformTag(): String

object Feature020Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature020Impl.run()
}
