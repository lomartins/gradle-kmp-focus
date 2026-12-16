package dev.luisamartins.focus.feature078.sample

import dev.luisamartins.focus.feature078.impl.Feature078Impl

expect fun samplePlatformTag(): String

object Feature078Sample {
    fun render(): String = "sample@" + samplePlatformTag() + " -> " + Feature078Impl.run()
}
