package dev.luisamartins.focus.feature052.sample

import dev.luisamartins.focus.feature052.impl.Feature052Impl

expect fun samplePlatformTag(): String

object Feature052Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature052Impl.run()
}
